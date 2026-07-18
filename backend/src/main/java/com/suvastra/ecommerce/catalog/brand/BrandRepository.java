package com.suvastra.ecommerce.catalog.brand;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Long> {

    Optional<Brand> findBySlug(String slug);

    boolean existsBySlug(String slug);

    Page<Brand> findByActiveTrueAndNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Brand> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
