package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.user.dto.PermissionResponse;
import com.suvastra.ecommerce.user.dto.RoleResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RolePermissionMapper {

    RoleResponse toResponse(Role role);

    PermissionResponse toResponse(Permission permission);

    List<PermissionResponse> toPermissionResponseList(List<Permission> permissions);
}
