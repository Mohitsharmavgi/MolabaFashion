package com.suvastra.ecommerce.catalog.product;

import com.suvastra.ecommerce.catalog.product.dto.ProductImageResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductSummaryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "subcategoryId", source = "subcategory.id")
    @Mapping(target = "subcategoryName", source = "subcategory.name")
    @Mapping(target = "brandId", source = "brand.id")
    @Mapping(target = "brandName", source = "brand.name")
    @Mapping(target = "discountedPrice", expression = "java(product.getDiscountedPrice())")
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "variants", ignore = true)
    ProductResponse toResponse(Product product);

    ProductImageResponse toImageResponse(ProductImage image);

    @Mapping(target = "id", source = "product.id")
    @Mapping(target = "name", source = "product.name")
    @Mapping(target = "slug", source = "product.slug")
    @Mapping(target = "brandName", source = "product.brand.name")
    @Mapping(target = "gender", source = "product.gender")
    @Mapping(target = "basePrice", source = "product.basePrice")
    @Mapping(target = "discountPercentage", source = "product.discountPercentage")
    @Mapping(target = "discountedPrice", expression = "java(product.getDiscountedPrice())")
    @Mapping(target = "avgRating", source = "product.avgRating")
    @Mapping(target = "reviewCount", source = "product.reviewCount")
    @Mapping(target = "featured", source = "product.featured")
    @Mapping(target = "trending", source = "product.trending")
    @Mapping(target = "newArrival", source = "product.newArrival")
    @Mapping(target = "bestSeller", source = "product.bestSeller")
    @Mapping(target = "festivalSpecial", source = "product.festivalSpecial")
    @Mapping(target = "primaryImageUrl", ignore = true)
    @Mapping(target = "inStock", ignore = true)
    ProductSummaryResponse toSummaryResponse(Product product);
}
