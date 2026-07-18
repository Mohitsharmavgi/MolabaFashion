package com.suvastra.ecommerce.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    Optional<OrderItem> findByIdAndOrderId(Long id, Long orderId);

    @Query("select oi from OrderItem oi where oi.order.user.id = :userId and oi.product.id = :productId "
            + "and oi.itemStatus = 'ACTIVE'")
    List<OrderItem> findPurchasedByUserAndProduct(Long userId, Long productId);
}
