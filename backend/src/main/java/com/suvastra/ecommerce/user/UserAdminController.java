package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.user.dto.UserAdminResponse;
import com.suvastra.ecommerce.user.dto.UserAdminUpdateRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('USER_MANAGE')")
@Tag(name = "User Management", description = "[Admin] Manage customer/employee/admin accounts, roles and status")
public class UserAdminController {

    private final UserAdminService userAdminService;

    @GetMapping
    @Operation(summary = "List/search users, optionally filtered by role")
    public ResponseEntity<ApiResponse<PageResponse<UserAdminResponse>>> search(
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userAdminService.search(role, search, pageable)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a user's details")
    public ResponseEntity<ApiResponse<UserAdminResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userAdminService.getById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a user's role and/or active status")
    public ResponseEntity<ApiResponse<UserAdminResponse>> update(
            @PathVariable Long id, @Valid @RequestBody UserAdminUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", userAdminService.update(id, request)));
    }
}
