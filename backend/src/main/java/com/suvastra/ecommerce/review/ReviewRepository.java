package com.suvastra.ecommerce.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByProductIdAndApprovedTrueOrderByCreatedAtDesc(Long productId, Pageable pageable);

    Page<Review> findAllByOrderByCreatedAtDesc(Pageable pageable);

    boolean existsByUserIdAndProductId(Long userId, Long productId);

    @Query("select coalesce(avg(r.rating), 0) from Review r where r.product.id = :productId and r.approved = true")
    Double findAverageRatingForProduct(Long productId);

    long countByProductIdAndApprovedTrue(Long productId);

    Optional<Review> findByIdAndUserId(Long id, Long userId);
}
