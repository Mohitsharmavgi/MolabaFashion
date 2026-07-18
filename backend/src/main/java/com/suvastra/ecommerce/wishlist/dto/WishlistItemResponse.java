package com.suvastra.ecommerce.wishlist.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemResponse {
    private Long wishlistId;
    private Long productId;
    private String name;
    private String slug;
    private String primaryImageUrl;
    private BigDecimal basePrice;
    private BigDecimal discountedPrice;
    private BigDecimal avgRating;
    private boolean inStock;
    private LocalDateTime addedAt;
}
