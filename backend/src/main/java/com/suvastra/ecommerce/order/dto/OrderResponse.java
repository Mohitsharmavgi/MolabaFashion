package com.suvastra.ecommerce.order.dto;

import com.suvastra.ecommerce.address.dto.AddressResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private String orderNumber;
    private List<OrderItemResponse> items;
    private AddressResponse shippingAddress;
    private AddressResponse billingAddress;
    private String couponCode;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal shippingCharge;
    private BigDecimal gstAmount;
    private BigDecimal grandTotal;
    private String paymentMethod;
    private String paymentStatus;
    private String orderStatus;
    private String trackingNumber;
    private String courierName;
    private String cancellationReason;
    private List<OrderStatusHistoryResponse> statusHistory;
    private LocalDateTime placedAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
}
