package com.suvastra.ecommerce.cart.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartItemResponse {
    private Long itemId;
    private Long productId;
    private String productName;
    private String slug;
    private String primaryImageUrl;
    private Long variantId;
    private String color;
    private String size;
    private BigDecimal unitPrice;
    private int quantity;
    private BigDecimal lineTotal;
    private int availableQuantity;
    private boolean inStock;
    private boolean savedForLater;
}
