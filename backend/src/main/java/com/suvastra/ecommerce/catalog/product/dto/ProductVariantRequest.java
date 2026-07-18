package com.suvastra.ecommerce.catalog.product.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductVariantRequest {

    @NotBlank(message = "Color is required")
    private String color;

    private String colorHex;

    @NotBlank(message = "Size is required")
    private String size;

    /** Optional — auto-generated from the product SKU + color + size when left blank. */
    private String sku;

    private String barcode;

    private BigDecimal priceOverride;

    private boolean active = true;

    @PositiveOrZero(message = "Initial stock cannot be negative")
    private int initialStock = 0;
}
