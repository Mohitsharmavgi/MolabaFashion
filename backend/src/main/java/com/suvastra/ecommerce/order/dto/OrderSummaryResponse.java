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
public class OrderSummaryResponse {
    private Long id;
    private String orderNumber;
    private int itemCount;
    private String thumbnailUrl;
    private BigDecimal grandTotal;
    private String paymentStatus;
    private String orderStatus;
    private LocalDateTime placedAt;
}
