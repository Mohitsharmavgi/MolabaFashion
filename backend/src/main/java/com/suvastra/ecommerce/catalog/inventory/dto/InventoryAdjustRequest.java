package com.suvastra.ecommerce.catalog.inventory.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InventoryAdjustRequest {

    /** Positive to add stock (restock), negative to remove (damage/write-off). */
    @NotNull(message = "Quantity change is required")
    private Integer quantityChange;

    private String remarks;

    private Integer reorderLevel;

    private String warehouseLocation;
}
