package com.suvastra.ecommerce.reporting;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.reporting.dto.DashboardSummaryResponse;
import com.suvastra.ecommerce.reporting.dto.MonthlySalesPointResponse;
import com.suvastra.ecommerce.reporting.dto.RecentOrderResponse;
import com.suvastra.ecommerce.reporting.dto.TopProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('REPORT_VIEW')")
@Tag(name = "Dashboard & Reports", description = "[Admin/Employee] Sales analytics, top products, recent orders, low stock")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    @Operation(summary = "Get top-level KPI summary cards")
    public ResponseEntity<ApiResponse<DashboardSummaryResponse>> summary() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getSummary()));
    }

    @GetMapping("/monthly-sales")
    @Operation(summary = "Get monthly order count + revenue for the trailing N months (default 12)")
    public ResponseEntity<ApiResponse<List<MonthlySalesPointResponse>>> monthlySales(
            @RequestParam(defaultValue = "12") int months) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getMonthlySales(months)));
    }

    @GetMapping("/top-products")
    @Operation(summary = "Get the best-selling active products by units sold")
    public ResponseEntity<ApiResponse<List<TopProductResponse>>> topProducts(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getTopProducts(limit)));
    }

    @GetMapping("/recent-orders")
    @Operation(summary = "Get the 10 most recently placed orders")
    public ResponseEntity<ApiResponse<List<RecentOrderResponse>>> recentOrders() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getRecentOrders()));
    }
}
