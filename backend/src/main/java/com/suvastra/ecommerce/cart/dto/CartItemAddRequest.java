package com.suvastra.ecommerce.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemAddRequest {

    @NotNull(message = "Product variant is required")
    private Long productVariantId;

    @Positive(message = "Quantity must be at least 1")
    private int quantity = 1;
}
