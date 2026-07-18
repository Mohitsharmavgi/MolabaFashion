package com.suvastra.ecommerce.reporting;

import com.suvastra.ecommerce.catalog.inventory.InventoryRepository;
import com.suvastra.ecommerce.catalog.product.Product;
import com.suvastra.ecommerce.catalog.product.ProductRepository;
import com.suvastra.ecommerce.order.Order;
import com.suvastra.ecommerce.order.OrderRepository;
import com.suvastra.ecommerce.order.OrderStatus;
import com.suvastra.ecommerce.reporting.dto.DashboardSummaryResponse;
import com.suvastra.ecommerce.reporting.dto.MonthlySalesPointResponse;
import com.suvastra.ecommerce.reporting.dto.RecentOrderResponse;
import com.suvastra.ecommerce.reporting.dto.TopProductResponse;
import com.suvastra.ecommerce.user.RoleNames;
import com.suvastra.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        return DashboardSummaryResponse.builder()
                .totalRevenue(orderRepository.sumRevenue())
                .totalOrders(orderRepository.countByOrderStatusNot(OrderStatus.CANCELLED))
                .totalCustomers(userRepository.countByRole_Name(RoleNames.CUSTOMER))
                .totalProducts(productRepository.count())
                .lowStockCount(inventoryRepository.countLowStock())
                .build();
    }

    @Transactional(readOnly = true)
    public List<MonthlySalesPointResponse> getMonthlySales(int months) {
        LocalDateTime since = LocalDateTime.now().minusMonths(months);
        return orderRepository.findMonthlySales(since).stream()
                .map(row -> MonthlySalesPointResponse.builder()
                        .month((String) row[0])
                        .orderCount(((Number) row[1]).longValue())
                        .revenue(row[2] instanceof BigDecimal bd ? bd : new BigDecimal(row[2].toString()))
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TopProductResponse> getTopProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return productRepository.findByActiveTrueOrderByTotalSoldDesc(pageable).stream()
                .map(this::toTopProductResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RecentOrderResponse> getRecentOrders() {
        return orderRepository.findTop10ByOrderByPlacedAtDesc().stream()
                .map(this::toRecentOrderResponse)
                .toList();
    }

    private TopProductResponse toTopProductResponse(Product product) {
        return TopProductResponse.builder()
                .productId(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .totalSold(product.getTotalSold())
                .build();
    }

    private RecentOrderResponse toRecentOrderResponse(Order order) {
        return RecentOrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .customerName(order.getUser().getFullName())
                .grandTotal(order.getGrandTotal())
                .orderStatus(order.getOrderStatus().name())
                .placedAt(order.getPlacedAt())
                .build();
    }
}
