package com.suvastra.ecommerce.settings;

import com.suvastra.ecommerce.settings.dto.SettingResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SettingMapper {
    SettingResponse toResponse(Setting setting);
}
