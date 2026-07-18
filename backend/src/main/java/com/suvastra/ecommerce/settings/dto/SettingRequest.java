package com.suvastra.ecommerce.settings.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SettingRequest {

    @NotBlank(message = "Setting key is required")
    private String settingKey;

    private String settingValue;

    private String description;
}
