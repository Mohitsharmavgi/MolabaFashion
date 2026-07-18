package com.suvastra.ecommerce.cms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CmsPageRepository extends JpaRepository<CmsPage, Long> {
    Optional<CmsPage> findBySlugAndPublishedTrue(String slug);

    Optional<CmsPage> findBySlug(String slug);

    boolean existsBySlug(String slug);
}
