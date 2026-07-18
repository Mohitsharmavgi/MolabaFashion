package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.common.exception.ConflictException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.user.dto.RoleRequest;
import com.suvastra.ecommerce.user.dto.RoleResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleAdminService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionMapper roleMapper;

    @Transactional(readOnly = true)
    public List<RoleResponse> listAll() {
        return roleRepository.findAll().stream().map(roleMapper::toResponse).toList();
    }

    @Transactional
    public RoleResponse create(RoleRequest request) {
        if (roleRepository.findByName(request.getName()).isPresent()) {
            throw new ConflictException("A role with this name already exists");
        }
        Role role = Role.builder()
                .name(request.getName())
                .description(request.getDescription())
                .permissions(resolvePermissions(request.getPermissionIds()))
                .build();
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public RoleResponse update(Long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Role", "id", id));
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setPermissions(resolvePermissions(request.getPermissionIds()));
        return roleMapper.toResponse(roleRepository.save(role));
    }

    @Transactional
    public void delete(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Role", "id", id));
        if (List.of(RoleNames.ADMIN, RoleNames.CUSTOMER, RoleNames.EMPLOYEE).contains(role.getName())) {
            throw new ConflictException("Built-in roles cannot be deleted");
        }
        roleRepository.delete(role);
    }

    private Set<Permission> resolvePermissions(Set<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return new HashSet<>();
        }
        return new HashSet<>(permissionRepository.findAllById(permissionIds));
    }
}
