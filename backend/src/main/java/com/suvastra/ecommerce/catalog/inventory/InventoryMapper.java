package com.suvastra.ecommerce.catalog.inventory;

import com.suvastra.ecommerce.catalog.inventory.dto.InventoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    @Mapping(target = "productVariantId", source = "productVariant.id")
    @Mapping(target = "productName", source = "productVariant.product.name")
    @Mapping(target = "sku", source = "productVariant.sku")
    @Mapping(target = "color", source = "productVariant.color")
    @Mapping(target = "size", source = "productVariant.size")
    @Mapping(target = "availableQuantity", expression = "java(inventory.getAvailableQuantity())")
    InventoryResponse toResponse(Inventory inventory);
}
