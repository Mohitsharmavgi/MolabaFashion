package com.suvastra.ecommerce.review;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.review.dto.ReportReviewRequest;
import com.suvastra.ecommerce.review.dto.ReviewCreateRequest;
import com.suvastra.ecommerce.review.dto.ReviewResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Product reviews: browse (public), submit/like/report (customer), moderate (admin)")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/product/{productId}")
    @Operation(summary = "List approved reviews for a product")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> listForProduct(
            @PathVariable Long productId, @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 10) Pageable pageable) {
        Long currentUserId = principal != null ? principal.getId() : null;
        return ResponseEntity.ok(ApiResponse.success(reviewService.listForProduct(productId, currentUserId, pageable)));
    }

    @PostMapping
    @Operation(summary = "Submit a review (one per product per customer)")
    public ResponseEntity<ApiResponse<ReviewResponse>> create(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody ReviewCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Review submitted successfully", reviewService.create(principal.getId(), request)));
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "Toggle like on a review")
    public ResponseEntity<ApiResponse<ReviewResponse>> toggleLike(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.toggleLike(principal.getId(), id)));
    }

    @PostMapping("/{id}/report")
    @Operation(summary = "Report a review as inappropriate")
    public ResponseEntity<ApiResponse<Void>> report(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
            @Valid @RequestBody ReportReviewRequest request) {
        reviewService.report(principal.getId(), id, request);
        return ResponseEntity.ok(ApiResponse.message("Review reported. Our team will look into it."));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('REVIEW_MODERATE')")
    @Operation(summary = "[Admin] List all reviews for moderation")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> searchForAdmin(
            @RequestParam(required = false) String search, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.searchForAdmin(pageable)));
    }

    @PutMapping("/admin/{id}/approve")
    @PreAuthorize("hasAuthority('REVIEW_MODERATE')")
    @Operation(summary = "[Admin] Approve or hide a review")
    public ResponseEntity<ApiResponse<ReviewResponse>> setApproved(
            @PathVariable Long id, @RequestParam boolean approved) {
        return ResponseEntity.ok(ApiResponse.success(reviewService.setApproved(id, approved)));
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasAuthority('REVIEW_MODERATE')")
    @Operation(summary = "[Admin] Delete a review")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        reviewService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Review deleted successfully"));
    }
}
