package com.suvastra.ecommerce.notification;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.notification.dto.NotificationBroadcastRequest;
import com.suvastra.ecommerce.notification.dto.NotificationResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app notifications for the current user, and broadcast (admin)")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    @Operation(summary = "List the current user's notifications")
    public ResponseEntity<ApiResponse<PageResponse<NotificationResponse>>> list(
            @AuthenticationPrincipal UserPrincipal principal, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.listForUser(principal.getId(), pageable)));
    }

    @GetMapping("/me/unread-count")
    @Operation(summary = "Get the current user's unread notification count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.unreadCount(principal.getId())));
    }

    @PutMapping("/me/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<ApiResponse<NotificationResponse>> markRead(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.markRead(principal.getId(), id)));
    }

    @PutMapping("/me/read-all")
    @Operation(summary = "Mark all of the current user's notifications as read")
    public ResponseEntity<ApiResponse<Void>> markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markAllRead(principal.getId());
        return ResponseEntity.ok(ApiResponse.message("All notifications marked as read"));
    }

    @PostMapping("/broadcast")
    @PreAuthorize("hasAuthority('NOTIFICATION_MANAGE')")
    @Operation(summary = "[Admin] Broadcast a notification to all active customers")
    public ResponseEntity<ApiResponse<String>> broadcast(@Valid @RequestBody NotificationBroadcastRequest request) {
        int count = notificationService.broadcastToCustomers(request);
        return ResponseEntity.ok(ApiResponse.success("Notification sent to %d customer(s)".formatted(count), null));
    }
}
