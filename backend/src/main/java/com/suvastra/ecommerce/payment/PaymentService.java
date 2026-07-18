package com.suvastra.ecommerce.payment;

import com.suvastra.ecommerce.catalog.inventory.InventoryService;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.BusinessRuleException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.order.Order;
import com.suvastra.ecommerce.order.OrderItem;
import com.suvastra.ecommerce.order.OrderRepository;
import com.suvastra.ecommerce.order.OrderStatus;
import com.suvastra.ecommerce.order.OrderStatusHistory;
import com.suvastra.ecommerce.order.OrderStatusHistoryRepository;
import com.suvastra.ecommerce.order.PaymentMethod;
import com.suvastra.ecommerce.order.PaymentStatus;
import com.suvastra.ecommerce.payment.dto.PaymentVerifyRequest;
import com.suvastra.ecommerce.payment.dto.RazorpayOrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final InventoryService inventoryService;
    private final RazorpayService razorpayService;
    private final RazorpayProperties razorpayProperties;

    @Transactional
    public RazorpayOrderResponse createGatewayOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", orderId));

        if (order.getPaymentMethod() == PaymentMethod.COD) {
            throw new BusinessRuleException("Cash on Delivery orders do not require online payment");
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessRuleException("This order has already been paid for");
        }

        RazorpayService.RazorpayOrder razorpayOrder = razorpayService.createOrder(order.getOrderNumber(), order.getGrandTotal());

        Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
        if (payment == null) {
            payment = Payment.builder().order(order).amount(order.getGrandTotal()).build();
        }
        payment.setGatewayOrderId(razorpayOrder.gatewayOrderId());
        payment.setStatus(PaymentGatewayStatus.INITIATED);
        paymentRepository.save(payment);

        return RazorpayOrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .razorpayOrderId(razorpayOrder.gatewayOrderId())
                .razorpayKeyId(razorpayProperties.getKeyId())
                .amountInPaise(razorpayOrder.amountInPaise())
                .currency(razorpayOrder.currency())
                .build();
    }

    @Transactional
    public void verifyAndConfirm(Long userId, Long orderId, PaymentVerifyRequest request) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", orderId));
        Payment payment = paymentRepository.findByOrderId(order.getId())
                .orElseThrow(() -> ResourceNotFoundException.of("Payment", "orderId", orderId));

        boolean valid = razorpayService.verifySignature(
                request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());

        if (!valid) {
            payment.setStatus(PaymentGatewayStatus.FAILED);
            paymentRepository.save(payment);

            order.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(order);
            for (OrderItem item : order.getItems()) {
                inventoryService.release(item.getProductVariant().getId(), item.getQuantity(), "PAYMENT_FAILED", order.getId());
            }
            addHistory(order, "PAYMENT_FAILED", "Razorpay signature verification failed");
            throw new BadRequestException("Payment verification failed. Please try again.");
        }

        payment.setGatewayPaymentId(request.getRazorpayPaymentId());
        payment.setGatewaySignature(request.getRazorpaySignature());
        payment.setStatus(PaymentGatewayStatus.SUCCESS);
        payment.setPaidAt(LocalDateTime.now());
        paymentRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.PAID);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);

        for (OrderItem item : order.getItems()) {
            inventoryService.deduct(item.getProductVariant().getId(), item.getQuantity(), "ORDER", order.getId());
        }
        addHistory(order, OrderStatus.CONFIRMED.name(), "Payment received via Razorpay");
    }

    private void addHistory(Order order, String status, String remarks) {
        statusHistoryRepository.save(OrderStatusHistory.builder().order(order).status(status).remarks(remarks).build());
    }
}
