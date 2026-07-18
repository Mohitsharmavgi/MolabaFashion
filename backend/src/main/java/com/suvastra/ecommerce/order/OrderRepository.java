package com.suvastra.ecommerce.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long>, JpaSpecificationExecutor<Order> {

    Optional<Order> findByOrderNumber(String orderNumber);

    Optional<Order> findByIdAndUserId(Long id, Long userId);

    Page<Order> findByUserIdOrderByPlacedAtDesc(Long userId, Pageable pageable);

    Optional<Order> findByOrderNumberAndUser_Phone(String orderNumber, String phone);

    long countByOrderStatusNot(OrderStatus orderStatus);

    @Query("select coalesce(sum(o.grandTotal), 0) from Order o where o.orderStatus <> 'CANCELLED'")
    BigDecimal sumRevenue();

    List<Order> findTop10ByOrderByPlacedAtDesc();

    @Query(value = """
            select date_format(placed_at, '%Y-%m') as month, count(*) as order_count, coalesce(sum(grand_total), 0) as revenue
            from orders
            where order_status <> 'CANCELLED' and placed_at >= :since
            group by date_format(placed_at, '%Y-%m')
            order by month
            """, nativeQuery = true)
    List<Object[]> findMonthlySales(@Param("since") LocalDateTime since);
}
