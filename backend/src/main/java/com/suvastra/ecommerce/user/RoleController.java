package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.user.dto.PermissionResponse;
import com.suvastra.ecommerce.user.dto.RoleRequest;
import com.suvastra.ecommerce.user.dto.RoleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_MANAGE')")
@Tag(name = "Role & Permission Management", description = "[Admin] Manage roles and their assigned permissions")
public class RoleController {

    private final RoleAdminService roleAdminService;
    private final PermissionRepository permissionRepository;
    private final RolePermissionMapper roleMapper;

    @GetMapping
    @Operation(summary = "List all roles with their assigned permissions")
    public ResponseEntity<ApiResponse<List<RoleResponse>>> listRoles() {
        return ResponseEntity.ok(ApiResponse.success(roleAdminService.listAll()));
    }

    @GetMapping("/permissions")
    @Operation(summary = "List all available permissions")
    public ResponseEntity<ApiResponse<List<PermissionResponse>>> listPermissions() {
        return ResponseEntity.ok(ApiResponse.success(roleMapper.toPermissionResponseList(permissionRepository.findAll())));
    }

    @PostMapping
    @Operation(summary = "Create a custom role")
    public ResponseEntity<ApiResponse<RoleResponse>> create(@Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Role created successfully", roleAdminService.create(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a role's name/description/permissions")
    public ResponseEntity<ApiResponse<RoleResponse>> update(
            @PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Role updated successfully", roleAdminService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a custom role (built-in roles cannot be deleted)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        roleAdminService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Role deleted successfully"));
    }
}
