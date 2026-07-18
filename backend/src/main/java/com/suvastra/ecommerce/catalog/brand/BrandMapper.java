package com.suvastra.ecommerce.catalog.brand;

import com.suvastra.ecommerce.catalog.brand.dto.BrandResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BrandMapper {
    BrandResponse toResponse(Brand brand);
}
