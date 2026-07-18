package com.suvastra.ecommerce.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RazorpayOrderResponse {
    private Long orderId;
    private String orderNumber;
    private String razorpayOrderId;
    private String razorpayKeyId;
    private long amountInPaise;
    private String currency;
}
