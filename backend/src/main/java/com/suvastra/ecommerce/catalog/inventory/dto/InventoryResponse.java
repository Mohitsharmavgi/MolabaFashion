package com.suvastra.ecommerce.catalog.inventory.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private Long productVariantId;
    private String productName;
    private String sku;
    private String color;
    private String size;
    private int quantity;
    private int reservedQuantity;
    private int availableQuantity;
    private int reorderLevel;
    private String warehouseLocation;
    private LocalDateTime lastRestockedAt;
    private LocalDateTime updatedAt;
}
