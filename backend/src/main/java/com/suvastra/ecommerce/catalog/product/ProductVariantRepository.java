package com.suvastra.ecommerce.catalog.product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    List<ProductVariant> findByProductId(Long productId);

    Optional<ProductVariant> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("""
            select distinct pv.product.id from ProductVariant pv join pv.inventory i
            where pv.product.id in :productIds and pv.active = true and (i.quantity - i.reservedQuantity) > 0
            """)
    List<Long> findProductIdsInStock(@Param("productIds") List<Long> productIds);
}
