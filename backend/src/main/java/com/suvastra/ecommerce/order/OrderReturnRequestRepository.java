package com.suvastra.ecommerce.order;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderReturnRequestRepository extends JpaRepository<OrderReturnRequest, Long> {

    List<OrderReturnRequest> findByOrderId(Long orderId);

    Page<OrderReturnRequest> findAllByOrderByRequestedAtDesc(Pageable pageable);

    boolean existsByOrderItemIdAndStatusNotIn(Long orderItemId, List<ReturnRequestStatus> statuses);
}
