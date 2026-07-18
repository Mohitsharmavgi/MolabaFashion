package com.suvastra.ecommerce.catalog.product;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Shared bulk-lookup helpers (primary image per product, in-stock product ids) used by any
 * feature that renders a product grid — catalog search, wishlist, cart, order history, etc.
 * Centralised here so each caller does one query per lookup instead of N+1 per product.
 */
@Service
@RequiredArgsConstructor
public class ProductCatalogQueryService {

    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;

    @Transactional(readOnly = true)
    public Map<Long, String> resolvePrimaryImages(List<Long> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        List<ProductImage> images = productImageRepository.findByProductIdInOrderByDisplayOrderAsc(productIds);
        Map<Long, String> result = new HashMap<>();
        Map<Long, List<ProductImage>> grouped = images.stream()
                .collect(Collectors.groupingBy(img -> img.getProduct().getId()));
        grouped.forEach((productId, imgs) -> {
            String url = imgs.stream().filter(ProductImage::isPrimary).findFirst()
                    .or(() -> imgs.stream().findFirst())
                    .map(ProductImage::getImageUrl)
                    .orElse(null);
            result.put(productId, url);
        });
        return result;
    }

    @Transactional(readOnly = true)
    public Set<Long> resolveInStockProductIds(List<Long> productIds) {
        if (productIds.isEmpty()) {
            return Set.of();
        }
        return new HashSet<>(productVariantRepository.findProductIdsInStock(productIds));
    }
}
