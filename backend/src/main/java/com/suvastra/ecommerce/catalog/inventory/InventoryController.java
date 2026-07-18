package com.suvastra.ecommerce.catalog.inventory;

import com.suvastra.ecommerce.catalog.inventory.dto.InventoryAdjustRequest;
import com.suvastra.ecommerce.catalog.inventory.dto.InventoryResponse;
import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('INVENTORY_MANAGE')")
@Tag(name = "Inventory", description = "[Admin/Employee] Stock levels and manual adjustments")
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/low-stock")
    @Operation(summary = "List variants at or below their reorder level")
    public ResponseEntity<ApiResponse<PageResponse<InventoryResponse>>> lowStock(
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.findLowStock(pageable)));
    }

    @GetMapping("/variant/{variantId}")
    @Operation(summary = "Get current stock for a product variant")
    public ResponseEntity<ApiResponse<InventoryResponse>> getByVariant(@PathVariable Long variantId) {
        return ResponseEntity.ok(ApiResponse.success(inventoryService.getByVariantId(variantId)));
    }

    @PutMapping("/variant/{variantId}/adjust")
    @Operation(summary = "Adjust stock for a product variant (positive = restock, negative = write-off)")
    public ResponseEntity<ApiResponse<InventoryResponse>> adjust(
            @PathVariable Long variantId, @Valid @RequestBody InventoryAdjustRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Stock adjusted successfully", inventoryService.adjust(variantId, request)));
    }
}
