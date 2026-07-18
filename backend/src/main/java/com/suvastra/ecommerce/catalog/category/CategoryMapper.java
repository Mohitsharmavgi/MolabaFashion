package com.suvastra.ecommerce.catalog.category;

import com.suvastra.ecommerce.catalog.category.dto.CategoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "subcategories", ignore = true)
    CategoryResponse toResponse(Category category);
}
