package com.suvastra.ecommerce.wishlist;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import com.suvastra.ecommerce.wishlist.dto.WishlistItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users/me/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Save, browse and remove wishlist products")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "List the current user's wishlist")
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(wishlistService.list(principal.getId())));
    }

    @PostMapping("/{productId}")
    @Operation(summary = "Add a product to the wishlist")
    public ResponseEntity<ApiResponse<WishlistItemResponse>> add(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.success("Added to wishlist", wishlistService.add(principal.getId(), productId)));
    }

    @DeleteMapping("/{productId}")
    @Operation(summary = "Remove a product from the wishlist")
    public ResponseEntity<ApiResponse<Void>> remove(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long productId) {
        wishlistService.remove(principal.getId(), productId);
        return ResponseEntity.ok(ApiResponse.message("Removed from wishlist"));
    }
}
