package com.suvastra.ecommerce.cart;

import com.suvastra.ecommerce.cart.dto.CartItemAddRequest;
import com.suvastra.ecommerce.cart.dto.CartItemUpdateRequest;
import com.suvastra.ecommerce.cart.dto.CartResponse;
import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Add/update/remove cart items, save-for-later")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get the current user's cart")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(cartService.getCart(principal.getId())));
    }

    @PostMapping("/items")
    @Operation(summary = "Add an item to the cart (merges quantity if the variant is already present)")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CartItemAddRequest request) {
        CartResponse response = cartService.addItem(principal.getId(), request.getProductVariantId(), request.getQuantity());
        return ResponseEntity.ok(ApiResponse.success("Added to cart", response));
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update a cart item's quantity")
    public ResponseEntity<ApiResponse<CartResponse>> updateQuantity(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId,
            @Valid @RequestBody CartItemUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                cartService.updateQuantity(principal.getId(), itemId, request.getQuantity())));
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove an item from the cart")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success("Item removed", cartService.removeItem(principal.getId(), itemId)));
    }

    @PutMapping("/items/{itemId}/save-for-later")
    @Operation(summary = "Move a cart item to 'saved for later'")
    public ResponseEntity<ApiResponse<CartResponse>> saveForLater(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(cartService.saveForLater(principal.getId(), itemId)));
    }

    @PutMapping("/items/{itemId}/move-to-cart")
    @Operation(summary = "Move a 'saved for later' item back into the active cart")
    public ResponseEntity<ApiResponse<CartResponse>> moveToCart(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long itemId) {
        return ResponseEntity.ok(ApiResponse.success(cartService.moveToCart(principal.getId(), itemId)));
    }
}
