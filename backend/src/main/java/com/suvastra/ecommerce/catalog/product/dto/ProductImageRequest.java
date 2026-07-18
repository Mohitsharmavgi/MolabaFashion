package com.suvastra.ecommerce.catalog.product.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductImageRequest {

    @NotBlank(message = "Image URL is required")
    private String imageUrl;

    private String altText;

    private int displayOrder = 0;

    private boolean primary = false;

    /** Optional: links this image to a specific color variant. */
    private Long variantId;
}
