package com.suvastra.ecommerce.catalog.inventory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
    Page<InventoryLog> findByProductVariantIdOrderByCreatedAtDesc(Long productVariantId, Pageable pageable);
}
