package com.suvastra.ecommerce.catalog.brand.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BrandRequest {

    @NotBlank(message = "Brand name is required")
    @Size(max = 150)
    private String name;

    private String logoUrl;

    private String description;

    private boolean active = true;
}
