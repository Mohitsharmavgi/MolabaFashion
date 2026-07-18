package com.suvastra.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnRequestResponse {
    private Long id;
    private Long orderId;
    private String orderNumber;
    private Long orderItemId;
    private String productName;
    private String requestType;
    private String reason;
    private String comments;
    private String status;
    private BigDecimal refundAmount;
    private LocalDateTime requestedAt;
    private LocalDateTime resolvedAt;
}
