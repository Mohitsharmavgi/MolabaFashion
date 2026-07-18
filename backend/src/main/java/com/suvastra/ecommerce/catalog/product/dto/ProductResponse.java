package com.suvastra.ecommerce.catalog.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String slug;
    private String description;
    private String shortDescription;
    private Long categoryId;
    private String categoryName;
    private Long subcategoryId;
    private String subcategoryName;
    private Long brandId;
    private String brandName;
    private String gender;
    private BigDecimal basePrice;
    private BigDecimal discountPercentage;
    private BigDecimal discountedPrice;
    private BigDecimal gstRate;
    private String sku;
    private String barcode;
    private String material;
    private String careInstructions;
    private boolean featured;
    private boolean trending;
    private boolean newArrival;
    private boolean bestSeller;
    private boolean festivalSpecial;
    private boolean active;
    private BigDecimal avgRating;
    private int reviewCount;
    private int totalSold;
    private String metaTitle;
    private String metaDescription;
    private String metaKeywords;
    private Set<String> tags;
    private List<ProductImageResponse> images;
    private List<ProductVariantResponse> variants;
}
