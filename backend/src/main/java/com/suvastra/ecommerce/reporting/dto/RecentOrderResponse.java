package com.suvastra.ecommerce.reporting.dto;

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
public class RecentOrderResponse {
    private Long orderId;
    private String orderNumber;
    private String customerName;
    private BigDecimal grandTotal;
    private String orderStatus;
    private LocalDateTime placedAt;
}
