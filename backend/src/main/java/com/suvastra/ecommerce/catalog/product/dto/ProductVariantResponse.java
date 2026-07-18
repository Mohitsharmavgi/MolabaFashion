package com.suvastra.ecommerce.catalog.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductVariantResponse {
    private Long id;
    private String color;
    private String colorHex;
    private String size;
    private String sku;
    private BigDecimal priceOverride;
    private BigDecimal effectivePrice;
    private boolean active;
    private int stockQuantity;
    private int availableQuantity;
    private boolean inStock;
}
