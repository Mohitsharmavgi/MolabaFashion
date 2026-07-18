package com.suvastra.ecommerce.catalog.product;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdInOrderByDisplayOrderAsc(List<Long> productIds);

    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(Long productId);
}
