package com.suvastra.ecommerce.catalog.product.dto;

import com.suvastra.ecommerce.catalog.product.ProductGender;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ProductRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 200)
    private String name;

    private String description;

    @Size(max = 500)
    private String shortDescription;

    @NotNull(message = "Category is required")
    private Long categoryId;

    private Long subcategoryId;

    private Long brandId;

    @NotNull(message = "Gender/audience is required")
    private ProductGender gender;

    @NotNull(message = "Base price is required")
    @Positive(message = "Base price must be greater than zero")
    private BigDecimal basePrice;

    @DecimalMin(value = "0.0", message = "Discount percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Discount percentage cannot exceed 100")
    private BigDecimal discountPercentage = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", message = "GST rate cannot be negative")
    private BigDecimal gstRate = new BigDecimal("5.00");

    @NotBlank(message = "SKU is required")
    private String sku;

    private String barcode;

    private String material;

    private String careInstructions;

    private boolean featured;
    private boolean trending;
    private boolean newArrival;
    private boolean bestSeller;
    private boolean festivalSpecial;
    private boolean active = true;

    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;

    private Set<String> tags;

    @Valid
    private List<ProductImageRequest> images;

    @Valid
    private List<ProductVariantRequest> variants;
}
