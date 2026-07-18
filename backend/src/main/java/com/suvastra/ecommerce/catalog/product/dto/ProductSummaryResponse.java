package com.suvastra.ecommerce.catalog.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Lightweight projection for product grids (home sections, listing pages, search results). */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummaryResponse {
    private Long id;
    private String name;
    private String slug;
    private String primaryImageUrl;
    private String brandName;
    private String gender;
    private BigDecimal basePrice;
    private BigDecimal discountPercentage;
    private BigDecimal discountedPrice;
    private BigDecimal avgRating;
    private int reviewCount;
    private boolean featured;
    private boolean trending;
    private boolean newArrival;
    private boolean bestSeller;
    private boolean festivalSpecial;
    private boolean inStock;
}
