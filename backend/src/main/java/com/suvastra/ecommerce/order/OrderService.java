package com.suvastra.ecommerce.order;

import com.suvastra.ecommerce.address.Address;
import com.suvastra.ecommerce.address.AddressMapper;
import com.suvastra.ecommerce.address.AddressRepository;
import com.suvastra.ecommerce.address.dto.AddressResponse;
import com.suvastra.ecommerce.cart.Cart;
import com.suvastra.ecommerce.cart.CartItem;
import com.suvastra.ecommerce.cart.CartItemRepository;
import com.suvastra.ecommerce.cart.CartService;
import com.suvastra.ecommerce.catalog.inventory.InventoryService;
import com.suvastra.ecommerce.catalog.product.ProductCatalogQueryService;
import com.suvastra.ecommerce.catalog.product.ProductVariant;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.BusinessRuleException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.util.OrderNumberGenerator;
import com.suvastra.ecommerce.coupon.Coupon;
import com.suvastra.ecommerce.coupon.CouponApplication;
import com.suvastra.ecommerce.coupon.CouponService;
import com.suvastra.ecommerce.email.EmailService;
import com.suvastra.ecommerce.order.dto.CancelOrderRequest;
import com.suvastra.ecommerce.order.dto.CheckoutRequest;
import com.suvastra.ecommerce.order.dto.OrderItemResponse;
import com.suvastra.ecommerce.order.dto.OrderResponse;
import com.suvastra.ecommerce.order.dto.OrderStatusHistoryResponse;
import com.suvastra.ecommerce.order.dto.OrderStatusUpdateRequest;
import com.suvastra.ecommerce.order.dto.OrderSummaryResponse;
import com.suvastra.ecommerce.order.dto.ReturnRequestCreateRequest;
import com.suvastra.ecommerce.order.dto.ReturnRequestResponse;
import com.suvastra.ecommerce.order.dto.ReturnRequestStatusUpdateRequest;
import com.suvastra.ecommerce.catalog.product.ProductVariantRepository;
import com.suvastra.ecommerce.settings.SettingsQueryService;
import com.suvastra.ecommerce.user.User;
import com.suvastra.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.suvastra.ecommerce.common.dto.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderService {

    private static final List<OrderStatus> CANCELLABLE_STATUSES =
            List.of(OrderStatus.PLACED, OrderStatus.CONFIRMED, OrderStatus.PROCESSING);
    private static final List<ReturnRequestStatus> TERMINAL_RETURN_STATUSES =
            List.of(ReturnRequestStatus.REJECTED, ReturnRequestStatus.COMPLETED);

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final OrderReturnRequestRepository returnRequestRepository;
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final CartService cartService;
    private final CartItemRepository cartItemRepository;
    private final CouponService couponService;
    private final InventoryService inventoryService;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final SettingsQueryService settingsQueryService;
    private final OrderNumberGenerator orderNumberGenerator;
    private final EmailService emailService;
    private final ProductCatalogQueryService catalogQueryService;

    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));

        Cart cart = cartService.getOrCreateCart(userId);
        List<CartItem> activeItems = cart.getItems().stream().filter(i -> !i.isSavedForLater()).toList();
        if (activeItems.isEmpty()) {
            throw new BusinessRuleException("Your cart is empty");
        }

        Address shippingAddress = findOwnedAddress(userId, request.getShippingAddressId());
        Address billingAddress = request.getBillingAddressId() != null
                ? findOwnedAddress(userId, request.getBillingAddressId())
                : shippingAddress;

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal totalGst = BigDecimal.ZERO;
        for (CartItem item : activeItems) {
            ProductVariant variant = item.getProductVariant();
            BigDecimal unitPrice = variant.getEffectivePrice();
            BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal gstRate = variant.getProduct().getGstRate();
            BigDecimal lineGst = lineSubtotal.multiply(gstRate)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(lineSubtotal);
            totalGst = totalGst.add(lineGst);
        }

        CouponApplication couponApplication = null;
        BigDecimal discountAmount = BigDecimal.ZERO;
        if (request.getCouponCode() != null && !request.getCouponCode().isBlank()) {
            couponApplication = couponService.validate(request.getCouponCode(), userId, subtotal);
            discountAmount = couponApplication.discountAmount();
        }

        BigDecimal freeShippingThreshold = settingsQueryService.getBigDecimal(
                "FREE_SHIPPING_THRESHOLD", new BigDecimal("1999.00"));
        BigDecimal defaultShippingCharge = settingsQueryService.getBigDecimal(
                "DEFAULT_SHIPPING_CHARGE", new BigDecimal("99.00"));
        BigDecimal shippingCharge = subtotal.compareTo(freeShippingThreshold) >= 0
                ? BigDecimal.ZERO : defaultShippingCharge;

        BigDecimal grandTotal = subtotal.subtract(discountAmount).add(shippingCharge).add(totalGst);

        // Re-validate availability at checkout time (cart items are availability-checked only, not reserved).
        for (CartItem item : activeItems) {
            ProductVariant variant = item.getProductVariant();
            if (!variant.isActive() || !variant.getProduct().isActive()) {
                throw new BusinessRuleException(
                        "%s is no longer available".formatted(variant.getProduct().getName()));
            }
        }

        Order order = Order.builder()
                .orderNumber(orderNumberGenerator.generate())
                .user(user)
                .shippingAddress(shippingAddress)
                .billingAddress(billingAddress)
                .coupon(couponApplication != null ? couponApplication.coupon() : null)
                .subtotal(subtotal)
                .discountAmount(discountAmount)
                .shippingCharge(shippingCharge)
                .gstAmount(totalGst)
                .grandTotal(grandTotal)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.PENDING)
                .orderStatus(request.getPaymentMethod() == PaymentMethod.COD ? OrderStatus.CONFIRMED : OrderStatus.PLACED)
                .customerNotes(request.getCustomerNotes())
                .placedAt(LocalDateTime.now())
                .build();
        order = orderRepository.save(order);

        for (CartItem item : activeItems) {
            ProductVariant variant = item.getProductVariant();
            BigDecimal unitPrice = variant.getEffectivePrice();
            BigDecimal lineSubtotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity()));
            BigDecimal gstRate = variant.getProduct().getGstRate();
            BigDecimal lineGst = lineSubtotal.multiply(gstRate)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(variant.getProduct())
                    .productVariant(variant)
                    .productNameSnapshot(variant.getProduct().getName())
                    .skuSnapshot(variant.getSku())
                    .color(variant.getColor())
                    .size(variant.getSize())
                    .unitPrice(unitPrice)
                    .quantity(item.getQuantity())
                    .gstRate(gstRate)
                    .gstAmount(lineGst)
                    .lineTotal(lineSubtotal.add(lineGst))
                    .build();
            order.getItems().add(orderItemRepository.save(orderItem));

            if (request.getPaymentMethod() == PaymentMethod.COD) {
                inventoryService.deduct(variant.getId(), item.getQuantity(), "ORDER", order.getId());
            } else {
                inventoryService.reserve(variant.getId(), item.getQuantity(), "ORDER", order.getId());
            }
        }

        addStatusHistory(order, order.getOrderStatus().name(),
                request.getPaymentMethod() == PaymentMethod.COD ? "Order confirmed (Cash on Delivery)" : "Order placed, awaiting payment");

        if (couponApplication != null) {
            couponService.recordUsage(couponApplication.coupon(), user, order.getId());
        }

        cartService.clearActiveItems(userId);

        emailService.sendTemplatedEmail("ORDER_CONFIRMATION", user.getEmail(), Map.of(
                "firstName", user.getFirstName(),
                "orderNumber", order.getOrderNumber(),
                "grandTotal", grandTotal.toPlainString()));

        return toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> myOrders(Long userId, Pageable pageable) {
        Page<Order> page = orderRepository.findByUserIdOrderByPlacedAtDesc(userId, pageable);
        List<Long> productIds = page.getContent().stream()
                .flatMap(o -> o.getItems().stream())
                .map(oi -> oi.getProduct().getId())
                .distinct()
                .toList();
        Map<Long, String> thumbnails = catalogQueryService.resolvePrimaryImages(productIds);

        List<OrderSummaryResponse> content = page.getContent().stream().map(order -> {
            String thumbnail = order.getItems().isEmpty() ? null
                    : thumbnails.get(order.getItems().get(0).getProduct().getId());
            return OrderSummaryResponse.builder()
                    .id(order.getId())
                    .orderNumber(order.getOrderNumber())
                    .itemCount(order.getItems().stream().mapToInt(OrderItem::getQuantity).sum())
                    .thumbnailUrl(thumbnail)
                    .grandTotal(order.getGrandTotal())
                    .paymentStatus(order.getPaymentStatus().name())
                    .orderStatus(order.getOrderStatus().name())
                    .placedAt(order.getPlacedAt())
                    .build();
        }).toList();

        return PageResponse.from(page, content);
    }

    @Transactional(readOnly = true)
    public OrderResponse getForUser(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", orderId));
        return toOrderResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getForAdmin(Long orderId) {
        return toOrderResponse(findById(orderId));
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> searchForAdmin(Pageable pageable) {
        Page<Order> page = orderRepository.findAll(pageable);
        List<OrderSummaryResponse> content = page.getContent().stream()
                .map(order -> OrderSummaryResponse.builder()
                        .id(order.getId())
                        .orderNumber(order.getOrderNumber())
                        .itemCount(order.getItems().stream().mapToInt(OrderItem::getQuantity).sum())
                        .grandTotal(order.getGrandTotal())
                        .paymentStatus(order.getPaymentStatus().name())
                        .orderStatus(order.getOrderStatus().name())
                        .placedAt(order.getPlacedAt())
                        .build())
                .toList();
        return PageResponse.from(page, content);
    }

    @Transactional(readOnly = true)
    public OrderResponse trackOrder(String orderNumber, String phone) {
        Order order = orderRepository.findByOrderNumberAndUser_Phone(orderNumber, phone)
                .orElseThrow(() -> new BadRequestException("No order found matching that order number and phone"));
        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse cancel(Long userId, Long orderId, CancelOrderRequest request) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", orderId));

        if (!CANCELLABLE_STATUSES.contains(order.getOrderStatus())) {
            throw new BusinessRuleException(
                    "Order cannot be cancelled once it has been shipped. Please request a return instead.");
        }

        if (order.getPaymentStatus() != PaymentStatus.FAILED) {
            for (OrderItem item : order.getItems()) {
                if (order.getPaymentStatus() == PaymentStatus.PAID || order.getPaymentMethod() == PaymentMethod.COD) {
                    inventoryService.restore(item.getProductVariant().getId(), item.getQuantity(), "ORDER_CANCEL", order.getId());
                } else {
                    inventoryService.release(item.getProductVariant().getId(), item.getQuantity(), "ORDER_CANCEL", order.getId());
                }
            }
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now());
        order.setCancellationReason(request.getReason());
        orderRepository.save(order);
        addStatusHistory(order, OrderStatus.CANCELLED.name(), request.getReason());

        return toOrderResponse(order);
    }

    @Transactional
    public OrderResponse adminUpdateStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = findById(orderId);
        order.setOrderStatus(request.getOrderStatus());
        if (request.getTrackingNumber() != null) {
            order.setTrackingNumber(request.getTrackingNumber());
        }
        if (request.getCourierName() != null) {
            order.setCourierName(request.getCourierName());
        }
        if (request.getOrderStatus() == OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }
        orderRepository.save(order);
        addStatusHistory(order, request.getOrderStatus().name(), request.getRemarks());

        if (request.getOrderStatus() == OrderStatus.SHIPPED) {
            emailService.sendTemplatedEmail("ORDER_SHIPPED", order.getUser().getEmail(), Map.of(
                    "firstName", order.getUser().getFirstName(),
                    "orderNumber", order.getOrderNumber(),
                    "courierName", order.getCourierName() == null ? "our delivery partner" : order.getCourierName(),
                    "trackingNumber", order.getTrackingNumber() == null ? "-" : order.getTrackingNumber()));
        }

        return toOrderResponse(order);
    }

    @Transactional
    public ReturnRequestResponse requestReturnOrExchange(Long userId, ReturnRequestCreateRequest request) {
        OrderItem orderItem = orderItemRepository.findById(request.getOrderItemId())
                .orElseThrow(() -> ResourceNotFoundException.of("OrderItem", "id", request.getOrderItemId()));
        Order order = orderItem.getOrder();
        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order item not found for this account");
        }
        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new BusinessRuleException("Returns/exchanges can only be requested after delivery");
        }
        if (returnRequestRepository.existsByOrderItemIdAndStatusNotIn(orderItem.getId(), TERMINAL_RETURN_STATUSES)) {
            throw new BusinessRuleException("A return/exchange request is already in progress for this item");
        }

        ProductVariant exchangeVariant = null;
        if (request.getRequestType() == ReturnRequestType.EXCHANGE) {
            if (request.getExchangeVariantId() == null) {
                throw new BadRequestException("An exchange variant must be selected");
            }
            exchangeVariant = productVariantRepository.findById(request.getExchangeVariantId())
                    .orElseThrow(() -> ResourceNotFoundException.of("ProductVariant", "id", request.getExchangeVariantId()));
        }

        OrderReturnRequest returnRequest = OrderReturnRequest.builder()
                .order(order)
                .orderItem(orderItem)
                .requestType(request.getRequestType())
                .reason(request.getReason())
                .comments(request.getComments())
                .exchangeVariant(exchangeVariant)
                .build();
        returnRequest = returnRequestRepository.save(returnRequest);

        return toReturnResponse(returnRequest);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReturnRequestResponse> searchReturnRequestsForAdmin(Pageable pageable) {
        Page<OrderReturnRequest> page = returnRequestRepository.findAllByOrderByRequestedAtDesc(pageable);
        return PageResponse.from(page, page.getContent().stream().map(this::toReturnResponse).toList());
    }

    @Transactional
    public ReturnRequestResponse adminUpdateReturnRequestStatus(Long requestId, ReturnRequestStatusUpdateRequest request) {
        OrderReturnRequest returnRequest = returnRequestRepository.findById(requestId)
                .orElseThrow(() -> ResourceNotFoundException.of("ReturnRequest", "id", requestId));

        returnRequest.setStatus(request.getStatus());
        if (request.getRefundAmount() != null) {
            returnRequest.setRefundAmount(request.getRefundAmount());
        }
        if (request.getStatus() == ReturnRequestStatus.COMPLETED) {
            returnRequest.setResolvedAt(LocalDateTime.now());
            OrderItem orderItem = returnRequest.getOrderItem();
            Order order = orderItem.getOrder();

            if (returnRequest.getRequestType() == ReturnRequestType.RETURN) {
                orderItem.setItemStatus(OrderItemStatus.RETURNED);
                inventoryService.restore(orderItem.getProductVariant().getId(), orderItem.getQuantity(),
                        "RETURN", returnRequest.getId());
                order.setPaymentStatus(PaymentStatus.PARTIALLY_REFUNDED);
            } else {
                orderItem.setItemStatus(OrderItemStatus.EXCHANGED);
                inventoryService.restore(orderItem.getProductVariant().getId(), orderItem.getQuantity(),
                        "EXCHANGE", returnRequest.getId());
                inventoryService.deduct(returnRequest.getExchangeVariant().getId(), orderItem.getQuantity(),
                        "EXCHANGE", returnRequest.getId());
            }
            orderItemRepository.save(orderItem);
            orderRepository.save(order);
        }

        return toReturnResponse(returnRequestRepository.save(returnRequest));
    }

    private void addStatusHistory(Order order, String status, String remarks) {
        statusHistoryRepository.save(OrderStatusHistory.builder().order(order).status(status).remarks(remarks).build());
    }

    private Address findOwnedAddress(Long userId, Long addressId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new BadRequestException("Address not found for this account"));
    }

    private Order findById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", orderId));
    }

    private OrderResponse toOrderResponse(Order order) {
        List<Long> productIds = order.getItems().stream().map(oi -> oi.getProduct().getId()).distinct().toList();
        Map<Long, String> images = catalogQueryService.resolvePrimaryImages(productIds);

        List<OrderItemResponse> itemResponses = order.getItems().stream().map(item -> OrderItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productSlug(item.getProduct().getSlug())
                .primaryImageUrl(images.get(item.getProduct().getId()))
                .productName(item.getProductNameSnapshot())
                .sku(item.getSkuSnapshot())
                .color(item.getColor())
                .size(item.getSize())
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .gstAmount(item.getGstAmount())
                .lineTotal(item.getLineTotal())
                .itemStatus(item.getItemStatus().name())
                .build()).toList();

        List<OrderStatusHistoryResponse> historyResponses = order.getStatusHistory().stream()
                .map(h -> OrderStatusHistoryResponse.builder()
                        .status(h.getStatus()).remarks(h.getRemarks()).changedAt(h.getChangedAt()).build())
                .toList();

        AddressResponse shippingResponse = addressMapper.toResponse(order.getShippingAddress());
        AddressResponse billingResponse = addressMapper.toResponse(order.getBillingAddress());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .items(itemResponses)
                .shippingAddress(shippingResponse)
                .billingAddress(billingResponse)
                .couponCode(order.getCoupon() != null ? order.getCoupon().getCode() : null)
                .subtotal(order.getSubtotal())
                .discountAmount(order.getDiscountAmount())
                .shippingCharge(order.getShippingCharge())
                .gstAmount(order.getGstAmount())
                .grandTotal(order.getGrandTotal())
                .paymentMethod(order.getPaymentMethod().name())
                .paymentStatus(order.getPaymentStatus().name())
                .orderStatus(order.getOrderStatus().name())
                .trackingNumber(order.getTrackingNumber())
                .courierName(order.getCourierName())
                .cancellationReason(order.getCancellationReason())
                .statusHistory(historyResponses)
                .placedAt(order.getPlacedAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .build();
    }

    private ReturnRequestResponse toReturnResponse(OrderReturnRequest returnRequest) {
        return ReturnRequestResponse.builder()
                .id(returnRequest.getId())
                .orderId(returnRequest.getOrder().getId())
                .orderNumber(returnRequest.getOrder().getOrderNumber())
                .orderItemId(returnRequest.getOrderItem().getId())
                .productName(returnRequest.getOrderItem().getProductNameSnapshot())
                .requestType(returnRequest.getRequestType().name())
                .reason(returnRequest.getReason())
                .comments(returnRequest.getComments())
                .status(returnRequest.getStatus().name())
                .refundAmount(returnRequest.getRefundAmount())
                .requestedAt(returnRequest.getRequestedAt())
                .resolvedAt(returnRequest.getResolvedAt())
                .build();
    }

}
