package com.suvastra.ecommerce.catalog.inventory;

import com.suvastra.ecommerce.catalog.inventory.dto.InventoryAdjustRequest;
import com.suvastra.ecommerce.catalog.inventory.dto.InventoryResponse;
import com.suvastra.ecommerce.catalog.product.ProductVariant;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.BusinessRuleException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Central place for all stock mutations so every change is mirrored into inventory_logs for audit.
 * Reserve/release/deduct/restore are used by the cart & order flows (Phase 5); adjust is the
 * admin-facing manual stock correction (Phase 4/6).
 */
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final InventoryMapper inventoryMapper;

    @Transactional
    public Inventory createForVariant(ProductVariant variant, int initialQuantity) {
        Inventory inventory = Inventory.builder()
                .productVariant(variant)
                .quantity(Math.max(initialQuantity, 0))
                .reservedQuantity(0)
                .reorderLevel(5)
                .lastRestockedAt(initialQuantity > 0 ? LocalDateTime.now() : null)
                .build();
        return inventoryRepository.save(inventory);
    }

    @Transactional(readOnly = true)
    public InventoryResponse getByVariantId(Long variantId) {
        return inventoryMapper.toResponse(findByVariantId(variantId));
    }

    @Transactional(readOnly = true)
    public PageResponse<InventoryResponse> findLowStock(Pageable pageable) {
        Page<Inventory> page = inventoryRepository.findLowStock(pageable);
        return PageResponse.from(page, page.getContent().stream().map(inventoryMapper::toResponse).toList());
    }

    @Transactional
    public InventoryResponse adjust(Long variantId, InventoryAdjustRequest request) {
        Inventory inventory = findByVariantId(variantId);
        int newQuantity = inventory.getQuantity() + request.getQuantityChange();
        if (newQuantity < inventory.getReservedQuantity()) {
            throw new BusinessRuleException(
                    "Resulting stock (%d) cannot be less than reserved quantity (%d)"
                            .formatted(newQuantity, inventory.getReservedQuantity()));
        }
        inventory.setQuantity(newQuantity);
        if (request.getReorderLevel() != null) {
            inventory.setReorderLevel(request.getReorderLevel());
        }
        if (request.getWarehouseLocation() != null) {
            inventory.setWarehouseLocation(request.getWarehouseLocation());
        }
        if (request.getQuantityChange() > 0) {
            inventory.setLastRestockedAt(LocalDateTime.now());
        }
        inventoryRepository.save(inventory);

        logChange(inventory, request.getQuantityChange() > 0 ? InventoryChangeType.RESTOCK : InventoryChangeType.ADJUSTMENT,
                request.getQuantityChange(), "MANUAL_ADJUSTMENT", null, request.getRemarks());

        return inventoryMapper.toResponse(inventory);
    }

    /** Reserves stock at cart/checkout time so it can't be oversold; throws if insufficient available stock. */
    @Transactional
    public void reserve(Long variantId, int qty, String referenceType, Long referenceId) {
        Inventory inventory = findByVariantId(variantId);
        if (inventory.getAvailableQuantity() < qty) {
            throw new BusinessRuleException("Insufficient stock available for the requested quantity");
        }
        inventory.setReservedQuantity(inventory.getReservedQuantity() + qty);
        inventoryRepository.save(inventory);
        logChange(inventory, InventoryChangeType.RESERVATION, -qty, referenceType, referenceId, null);
    }

    /** Releases a previously reserved quantity without deducting stock (e.g. cart abandoned, order cancelled pre-payment). */
    @Transactional
    public void release(Long variantId, int qty, String referenceType, Long referenceId) {
        Inventory inventory = findByVariantId(variantId);
        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - qty));
        inventoryRepository.save(inventory);
        logChange(inventory, InventoryChangeType.RELEASE, qty, referenceType, referenceId, null);
    }

    /** Converts a reservation into an actual sale: decreases both quantity and reservedQuantity. */
    @Transactional
    public void deduct(Long variantId, int qty, String referenceType, Long referenceId) {
        Inventory inventory = findByVariantId(variantId);
        inventory.setQuantity(inventory.getQuantity() - qty);
        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - qty));
        inventoryRepository.save(inventory);
        logChange(inventory, InventoryChangeType.SALE, -qty, referenceType, referenceId, null);
    }

    /** Restocks previously sold units on a return/cancellation-after-fulfillment. */
    @Transactional
    public void restore(Long variantId, int qty, String referenceType, Long referenceId) {
        Inventory inventory = findByVariantId(variantId);
        inventory.setQuantity(inventory.getQuantity() + qty);
        inventoryRepository.save(inventory);
        logChange(inventory, InventoryChangeType.RETURN, qty, referenceType, referenceId, null);
    }

    private void logChange(Inventory inventory, InventoryChangeType type, int change, String referenceType,
                            Long referenceId, String remarks) {
        InventoryLog log = InventoryLog.builder()
                .productVariant(inventory.getProductVariant())
                .changeType(type)
                .quantityChange(change)
                .referenceType(referenceType)
                .referenceId(referenceId)
                .remarks(remarks)
                .build();
        inventoryLogRepository.save(log);
    }

    private Inventory findByVariantId(Long variantId) {
        return inventoryRepository.findByProductVariantId(variantId)
                .orElseThrow(() -> ResourceNotFoundException.of("Inventory", "productVariantId", variantId));
    }
}
