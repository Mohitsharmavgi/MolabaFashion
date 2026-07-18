package com.suvastra.ecommerce.catalog.subcategory;

import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubcategoryMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    SubcategoryResponse toResponse(Subcategory subcategory);
}
