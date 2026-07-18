package com.suvastra.ecommerce.catalog.product;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class ProductSearchCriteria {
    private String categorySlug;
    private String subcategorySlug;
    private String brandSlug;
    private ProductGender gender;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private String color;
    private String size;
    private BigDecimal minRating;
    private String keyword;
    private Boolean featured;
    private Boolean trending;
    private Boolean newArrival;
    private Boolean bestSeller;
    private Boolean festivalSpecial;
    /** When false (admin views), inactive products are included too. */
    @Builder.Default
    private boolean activeOnly = true;
}
