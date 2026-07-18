package com.suvastra.ecommerce.order;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.order.dto.CancelOrderRequest;
import com.suvastra.ecommerce.order.dto.CheckoutRequest;
import com.suvastra.ecommerce.order.dto.OrderResponse;
import com.suvastra.ecommerce.order.dto.OrderStatusUpdateRequest;
import com.suvastra.ecommerce.order.dto.OrderSummaryResponse;
import com.suvastra.ecommerce.order.dto.ReturnRequestCreateRequest;
import com.suvastra.ecommerce.order.dto.ReturnRequestResponse;
import com.suvastra.ecommerce.order.dto.ReturnRequestStatusUpdateRequest;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Checkout, order history, tracking, cancellation, returns/exchanges")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final InvoiceService invoiceService;

    @PostMapping("/checkout")
    @Operation(summary = "Place an order from the current cart")
    public ResponseEntity<ApiResponse<OrderResponse>> checkout(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Order placed successfully", orderService.checkout(principal.getId(), request)));
    }

    @GetMapping("/me")
    @Operation(summary = "List the current user's order history")
    public ResponseEntity<ApiResponse<PageResponse<OrderSummaryResponse>>> myOrders(
            @AuthenticationPrincipal UserPrincipal principal, @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(orderService.myOrders(principal.getId(), pageable)));
    }

    @GetMapping("/me/{id}")
    @Operation(summary = "Get order details for the current user")
    public ResponseEntity<ApiResponse<OrderResponse>> getMyOrder(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getForUser(principal.getId(), id)));
    }

    @GetMapping("/me/{id}/invoice")
    @Operation(summary = "Download the invoice PDF for one of the current user's orders")
    public ResponseEntity<byte[]> downloadInvoice(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        Order order = orderRepository.findByIdAndUserId(id, principal.getId())
                .orElseThrow(() -> ResourceNotFoundException.of("Order", "id", id));
        byte[] pdf = invoiceService.generateInvoicePdf(order);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"invoice-%s.pdf\"".formatted(order.getOrderNumber()))
                .body(pdf);
    }

    @PostMapping("/me/{id}/cancel")
    @Operation(summary = "Cancel an order (only while it hasn't shipped yet)")
    public ResponseEntity<ApiResponse<OrderResponse>> cancel(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id,
            @Valid @RequestBody CancelOrderRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Order cancelled successfully", orderService.cancel(principal.getId(), id, request)));
    }

    @GetMapping("/track")
    @Operation(summary = "Track an order by order number + registered phone number (no login required)")
    public ResponseEntity<ApiResponse<OrderResponse>> track(
            @RequestParam String orderNumber, @RequestParam String phone) {
        return ResponseEntity.ok(ApiResponse.success(orderService.trackOrder(orderNumber, phone)));
    }

    @PostMapping("/returns")
    @Operation(summary = "Request a return or exchange for a delivered order item")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> requestReturn(
            @AuthenticationPrincipal UserPrincipal principal, @Valid @RequestBody ReturnRequestCreateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Return/exchange request submitted", orderService.requestReturnOrExchange(principal.getId(), request)));
    }

    // ---------------------------------------------------------------- admin ----

    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Operation(summary = "[Admin] List all orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderSummaryResponse>>> searchForAdmin(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(orderService.searchForAdmin(pageable)));
    }

    @GetMapping("/admin/{id}")
    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Operation(summary = "[Admin] Get full order details")
    public ResponseEntity<ApiResponse<OrderResponse>> getForAdmin(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getForAdmin(id)));
    }

    @PutMapping("/admin/{id}/status")
    @PreAuthorize("hasAuthority('ORDER_UPDATE')")
    @Operation(summary = "[Admin] Update order status / tracking info")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Order status updated", orderService.adminUpdateStatus(id, request)));
    }

    @GetMapping("/admin/returns")
    @PreAuthorize("hasAuthority('ORDER_VIEW')")
    @Operation(summary = "[Admin] List return/exchange requests")
    public ResponseEntity<ApiResponse<PageResponse<ReturnRequestResponse>>> searchReturnRequests(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(orderService.searchReturnRequestsForAdmin(pageable)));
    }

    @PutMapping("/admin/returns/{id}/status")
    @PreAuthorize("hasAuthority('ORDER_UPDATE')")
    @Operation(summary = "[Admin] Approve/reject/complete a return or exchange request")
    public ResponseEntity<ApiResponse<ReturnRequestResponse>> updateReturnRequestStatus(
            @PathVariable Long id, @Valid @RequestBody ReturnRequestStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                "Return/exchange request updated", orderService.adminUpdateReturnRequestStatus(id, request)));
    }
}
