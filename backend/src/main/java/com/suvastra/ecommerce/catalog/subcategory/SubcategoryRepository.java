package com.suvastra.ecommerce.catalog.subcategory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {

    Optional<Subcategory> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Subcategory> findByCategoryIdAndActiveTrueOrderByDisplayOrderAsc(Long categoryId);

    List<Subcategory> findByCategoryIdOrderByDisplayOrderAsc(Long categoryId);

    List<Subcategory> findByActiveTrueOrderByDisplayOrderAsc();
}
