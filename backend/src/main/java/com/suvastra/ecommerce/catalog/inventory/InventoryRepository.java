package com.suvastra.ecommerce.catalog.inventory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductVariantId(Long productVariantId);

    @Query("select i from Inventory i where (i.quantity - i.reservedQuantity) <= i.reorderLevel")
    Page<Inventory> findLowStock(Pageable pageable);

    @Query("select count(i) from Inventory i where (i.quantity - i.reservedQuantity) <= i.reorderLevel")
    long countLowStock();

    @Query("select i from Inventory i where i.productVariant.product.id = :productId")
    java.util.List<Inventory> findByProductId(@Param("productId") Long productId);
}
