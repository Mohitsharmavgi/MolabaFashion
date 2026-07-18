package com.suvastra.ecommerce.user.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserAdminUpdateRequest {

    private String roleName;

    private Boolean active;
}
