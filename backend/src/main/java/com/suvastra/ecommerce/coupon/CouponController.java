package com.suvastra.ecommerce.coupon;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.coupon.dto.CouponRequest;
import com.suvastra.ecommerce.coupon.dto.CouponResponse;
import com.suvastra.ecommerce.coupon.dto.CouponValidateRequest;
import com.suvastra.ecommerce.coupon.dto.CouponValidationResponse;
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
@RequestMapping("/coupons")
@RequiredArgsConstructor
@Tag(name = "Coupons", description = "Validate a coupon at checkout (customer) and manage coupons (admin)")
public class CouponController {

    private final CouponService couponService;

    @PostMapping("/validate")
    @Operation(summary = "Validate a coupon code against the current cart subtotal and preview the discount")
    public ResponseEntity<ApiResponse<CouponValidationResponse>> validate(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CouponValidateRequest request) {
        CouponValidationResponse response = couponService.previewValidation(
                request.getCode(), principal.getId(), request.getCartSubtotal());
        return ResponseEntity.ok(ApiResponse.success("Coupon applied successfully", response));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    @Operation(summary = "[Admin] List/search coupons")
    public ResponseEntity<ApiResponse<PageResponse<CouponResponse>>> search(
            @RequestParam(required = false) String search, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(couponService.search(search, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    @Operation(summary = "[Admin] Create a coupon")
    public ResponseEntity<ApiResponse<CouponResponse>> create(@Valid @RequestBody CouponRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Coupon created successfully", couponService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    @Operation(summary = "[Admin] Update a coupon")
    public ResponseEntity<ApiResponse<CouponResponse>> update(
            @PathVariable Long id, @Valid @RequestBody CouponRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Coupon updated successfully", couponService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('COUPON_MANAGE')")
    @Operation(summary = "[Admin] Delete a coupon")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Coupon deleted successfully"));
    }
}
