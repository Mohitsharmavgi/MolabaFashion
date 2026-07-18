package com.suvastra.ecommerce.review.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {
    private Long id;
    private Long productId;
    private String reviewerName;
    private int rating;
    private String title;
    private String comment;
    private boolean verifiedPurchase;
    private int likeCount;
    private boolean likedByCurrentUser;
    private boolean approved;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
}
