package com.suvastra.ecommerce.banner;

import com.suvastra.ecommerce.banner.dto.BannerResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BannerMapper {
    BannerResponse toResponse(Banner banner);
}
