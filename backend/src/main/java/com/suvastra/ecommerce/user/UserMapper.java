package com.suvastra.ecommerce.user;

import com.suvastra.ecommerce.user.dto.UserAdminResponse;
import com.suvastra.ecommerce.user.dto.UserResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "role", source = "role.name")
    UserResponse toResponse(User user);

    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "role", source = "role.name")
    UserAdminResponse toAdminResponse(User user);
}
