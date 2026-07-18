package com.suvastra.ecommerce.wishlist;

import com.suvastra.ecommerce.catalog.product.Product;
import com.suvastra.ecommerce.catalog.product.ProductCatalogQueryService;
import com.suvastra.ecommerce.catalog.product.ProductRepository;
import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.user.User;
import com.suvastra.ecommerce.user.UserRepository;
import com.suvastra.ecommerce.wishlist.dto.WishlistItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductCatalogQueryService catalogQueryService;

    @Transactional(readOnly = true)
    public List<WishlistItemResponse> list(Long userId) {
        List<Wishlist> items = wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Long> productIds = items.stream().map(w -> w.getProduct().getId()).toList();

        Map<Long, String> primaryImages = catalogQueryService.resolvePrimaryImages(productIds);
        Set<Long> inStockIds = catalogQueryService.resolveInStockProductIds(productIds);

        return items.stream().map(w -> toResponse(w, primaryImages.get(w.getProduct().getId()),
                inStockIds.contains(w.getProduct().getId()))).toList();
    }

    @Transactional
    public WishlistItemResponse add(Long userId, Long productId) {
        if (wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw new ConflictException("This product is already in your wishlist");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", "id", productId));

        Wishlist wishlist = wishlistRepository.save(Wishlist.builder().user(user).product(product).build());

        String primaryImage = catalogQueryService.resolvePrimaryImages(List.of(productId)).get(productId);
        boolean inStock = catalogQueryService.resolveInStockProductIds(List.of(productId)).contains(productId);

        return toResponse(wishlist, primaryImage, inStock);
    }

    @Transactional
    public void remove(Long userId, Long productId) {
        if (!wishlistRepository.existsByUserIdAndProductId(userId, productId)) {
            throw ResourceNotFoundException.of("Wishlist item", "productId", productId);
        }
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
    }

    private WishlistItemResponse toResponse(Wishlist wishlist, String primaryImageUrl, boolean inStock) {
        Product product = wishlist.getProduct();
        return WishlistItemResponse.builder()
                .wishlistId(wishlist.getId())
                .productId(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .primaryImageUrl(primaryImageUrl)
                .basePrice(product.getBasePrice())
                .discountedPrice(product.getDiscountedPrice())
                .avgRating(product.getAvgRating())
                .inStock(inStock)
                .addedAt(wishlist.getCreatedAt())
                .build();
    }
}
