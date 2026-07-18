package com.suvastra.ecommerce.reporting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySalesPointResponse {
    private String month;
    private long orderCount;
    private BigDecimal revenue;
}
