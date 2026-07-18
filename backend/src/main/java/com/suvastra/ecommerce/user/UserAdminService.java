package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.audit.AuditLogService;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.security.UserPrincipal;
import com.suvastra.ecommerce.user.dto.UserAdminResponse;
import com.suvastra.ecommerce.user.dto.UserAdminUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserAdminService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public PageResponse<UserAdminResponse> search(String roleName, String keyword, Pageable pageable) {
        Page<User> page;
        if (roleName != null && !roleName.isBlank()) {
            page = userRepository.findByRole_Name(roleName, pageable);
        } else if (keyword != null && !keyword.isBlank()) {
            page = userRepository.findByFirstNameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword, keyword, pageable);
        } else {
            page = userRepository.findAll(pageable);
        }
        return PageResponse.from(page, page.getContent().stream().map(userMapper::toAdminResponse).toList());
    }

    @Transactional(readOnly = true)
    public UserAdminResponse getById(Long id) {
        return userMapper.toAdminResponse(findById(id));
    }

    @Transactional
    public UserAdminResponse update(Long id, UserAdminUpdateRequest request) {
        User user = findById(id);
        String previousRole = user.getRole().getName();
        boolean previousActive = user.isActive();

        if (request.getRoleName() != null) {
            Role role = roleRepository.findByName(request.getRoleName())
                    .orElseThrow(() -> ResourceNotFoundException.of("Role", "name", request.getRoleName()));
            user.setRole(role);
        }
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        User saved = userRepository.save(user);

        auditLogService.record(currentAdminId(), "USER_UPDATE", "User", id,
                Map.of("role", previousRole, "active", previousActive),
                Map.of("role", saved.getRole().getName(), "active", saved.isActive()));

        return userMapper.toAdminResponse(saved);
    }

    private Long currentAdminId() {
        Object principal = SecurityContextHolder.getContext().getAuthentication() != null
                ? SecurityContextHolder.getContext().getAuthentication().getPrincipal() : null;
        return principal instanceof UserPrincipal userPrincipal ? userPrincipal.getId() : null;
    }

    private User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("User", "id", id));
    }
}
