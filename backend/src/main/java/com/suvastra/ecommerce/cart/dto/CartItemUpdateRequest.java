package com.suvastra.ecommerce.cart.dto;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemUpdateRequest {

    @Positive(message = "Quantity must be at least 1")
    private int quantity;
}
