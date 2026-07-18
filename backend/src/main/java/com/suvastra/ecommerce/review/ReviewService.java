package com.suvastra.ecommerce.review;

import com.suvastra.ecommerce.catalog.product.Product;
import com.suvastra.ecommerce.catalog.product.ProductRepository;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.order.OrderItem;
import com.suvastra.ecommerce.order.OrderItemRepository;
import com.suvastra.ecommerce.review.dto.ReportReviewRequest;
import com.suvastra.ecommerce.review.dto.ReviewCreateRequest;
import com.suvastra.ecommerce.review.dto.ReviewResponse;
import com.suvastra.ecommerce.user.User;
import com.suvastra.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewLikeRepository reviewLikeRepository;
    private final ReviewReportRepository reviewReportRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderItemRepository orderItemRepository;

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> listForProduct(Long productId, Long currentUserId, Pageable pageable) {
        Page<Review> page = reviewRepository.findByProductIdAndApprovedTrueOrderByCreatedAtDesc(productId, pageable);
        List<ReviewResponse> content = page.getContent().stream()
                .map(r -> toResponse(r, currentUserId))
                .toList();
        return PageResponse.from(page, content);
    }

    @Transactional
    public ReviewResponse create(Long userId, ReviewCreateRequest request) {
        if (reviewRepository.existsByUserIdAndProductId(userId, request.getProductId())) {
            throw new ConflictException("You have already reviewed this product");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> ResourceNotFoundException.of("Product", "id", request.getProductId()));

        List<OrderItem> purchases = orderItemRepository.findPurchasedByUserAndProduct(userId, request.getProductId());
        boolean verifiedPurchase = !purchases.isEmpty();

        Review review = Review.builder()
                .product(product)
                .user(user)
                .orderItem(verifiedPurchase ? purchases.get(0) : null)
                .rating(request.getRating())
                .title(request.getTitle())
                .comment(request.getComment())
                .verifiedPurchase(verifiedPurchase)
                .build();
        review = reviewRepository.save(review);

        if (request.getImageUrls() != null) {
            for (String url : request.getImageUrls()) {
                review.getImages().add(ReviewImage.builder().review(review).imageUrl(url).build());
            }
        }

        recomputeProductRating(product);

        return toResponse(review, userId);
    }

    @Transactional
    public ReviewResponse toggleLike(Long userId, Long reviewId) {
        Review review = findById(reviewId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));

        reviewLikeRepository.findByReviewIdAndUserId(reviewId, userId).ifPresentOrElse(
                existing -> {
                    reviewLikeRepository.delete(existing);
                    review.setLikeCount(Math.max(0, review.getLikeCount() - 1));
                },
                () -> {
                    reviewLikeRepository.save(ReviewLike.builder().review(review).user(user).build());
                    review.setLikeCount(review.getLikeCount() + 1);
                });

        return toResponse(reviewRepository.save(review), userId);
    }

    @Transactional
    public void report(Long userId, Long reviewId, ReportReviewRequest request) {
        if (reviewReportRepository.existsByReviewIdAndUserId(reviewId, userId)) {
            throw new ConflictException("You have already reported this review");
        }
        Review review = findById(reviewId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));

        reviewReportRepository.save(ReviewReport.builder().review(review).user(user).reason(request.getReason()).build());
    }

    @Transactional(readOnly = true)
    public PageResponse<ReviewResponse> searchForAdmin(Pageable pageable) {
        Page<Review> page = reviewRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PageResponse.from(page, page.getContent().stream().map(r -> toResponse(r, null)).toList());
    }

    @Transactional
    public ReviewResponse setApproved(Long reviewId, boolean approved) {
        Review review = findById(reviewId);
        review.setApproved(approved);
        reviewRepository.save(review);
        recomputeProductRating(review.getProduct());
        return toResponse(review, null);
    }

    @Transactional
    public void delete(Long reviewId) {
        Review review = findById(reviewId);
        Product product = review.getProduct();
        reviewRepository.delete(review);
        recomputeProductRating(product);
    }

    private void recomputeProductRating(Product product) {
        Double avg = reviewRepository.findAverageRatingForProduct(product.getId());
        long count = reviewRepository.countByProductIdAndApprovedTrue(product.getId());
        product.setAvgRating(avg == null ? BigDecimal.ZERO : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP));
        product.setReviewCount((int) count);
        productRepository.save(product);
    }

    private ReviewResponse toResponse(Review review, Long currentUserId) {
        boolean likedByCurrentUser = currentUserId != null
                && reviewLikeRepository.findByReviewIdAndUserId(review.getId(), currentUserId).isPresent();

        return ReviewResponse.builder()
                .id(review.getId())
                .productId(review.getProduct().getId())
                .reviewerName(review.getUser().getFullName())
                .rating(review.getRating())
                .title(review.getTitle())
                .comment(review.getComment())
                .verifiedPurchase(review.isVerifiedPurchase())
                .likeCount(review.getLikeCount())
                .likedByCurrentUser(likedByCurrentUser)
                .approved(review.isApproved())
                .imageUrls(review.getImages().stream().map(ReviewImage::getImageUrl).toList())
                .createdAt(review.getCreatedAt())
                .build();
    }

    private Review findById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Review", "id", id));
    }
}
