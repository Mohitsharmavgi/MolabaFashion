package com.suvastra.ecommerce.catalog.subcategory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubcategoryRequest {

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotBlank(message = "Subcategory name is required")
    @Size(max = 100)
    private String name;

    private String description;

    private String imageUrl;

    private int displayOrder = 0;

    private boolean active = true;
}
