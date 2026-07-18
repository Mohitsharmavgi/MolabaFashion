package com.suvastra.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long id;
    private Long productId;
    private String productSlug;
    private String primaryImageUrl;
    private String productName;
    private String sku;
    private String color;
    private String size;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal gstAmount;
    private BigDecimal lineTotal;
    private String itemStatus;
}
