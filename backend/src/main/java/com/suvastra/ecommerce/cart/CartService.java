package com.suvastra.ecommerce.cart;

import com.suvastra.ecommerce.cart.dto.CartItemResponse;
import com.suvastra.ecommerce.cart.dto.CartResponse;
import com.suvastra.ecommerce.catalog.inventory.Inventory;
import com.suvastra.ecommerce.catalog.inventory.InventoryRepository;
import com.suvastra.ecommerce.catalog.product.Product;
import com.suvastra.ecommerce.catalog.product.ProductCatalogQueryService;
import com.suvastra.ecommerce.catalog.product.ProductVariant;
import com.suvastra.ecommerce.catalog.product.ProductVariantRepository;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.BusinessRuleException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.user.User;
import com.suvastra.ecommerce.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Cart items are NOT stock-reserved — only availability-checked — so browsing/abandoned carts
 * never lock up inventory for other shoppers. Reservation happens at checkout (see OrderService).
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;
    private final ProductCatalogQueryService catalogQueryService;

    @Transactional(readOnly = true)
    public CartResponse getCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse addItem(Long userId, Long variantId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        ProductVariant variant = findVariant(variantId);
        validateAvailable(variant, quantity);

        CartItem item = cartItemRepository.findByCartIdAndProductVariantId(cart.getId(), variantId)
                .orElse(null);
        if (item != null) {
            item.setQuantity(item.getQuantity() + quantity);
            item.setSavedForLater(false);
            validateAvailable(variant, item.getQuantity());
        } else {
            item = CartItem.builder().cart(cart).productVariant(variant).quantity(quantity).build();
            cart.getItems().add(item);
        }
        cartItemRepository.save(item);

        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(Long userId, Long itemId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findOwnedItem(cart, itemId);
        validateAvailable(item.getProductVariant(), quantity);
        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findOwnedItem(cart, itemId);
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse saveForLater(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findOwnedItem(cart, itemId);
        item.setSavedForLater(true);
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse moveToCart(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findOwnedItem(cart, itemId);
        validateAvailable(item.getProductVariant(), item.getQuantity());
        item.setSavedForLater(false);
        cartItemRepository.save(item);
        return toResponse(cart);
    }

    @Transactional
    public void clearActiveItems(Long userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartItem> toRemove = cart.getItems().stream().filter(i -> !i.isSavedForLater()).toList();
        toRemove.forEach(cartItemRepository::delete);
        cart.getItems().removeAll(toRemove);
    }

    @Transactional
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> ResourceNotFoundException.of("User", "id", userId));
            return cartRepository.save(Cart.builder().user(user).build());
        });
    }

    private void validateAvailable(ProductVariant variant, int requestedQuantity) {
        if (!variant.isActive() || !variant.getProduct().isActive()) {
            throw new BadRequestException("This product is currently unavailable");
        }
        Inventory inventory = inventoryRepository.findByProductVariantId(variant.getId())
                .orElseThrow(() -> ResourceNotFoundException.of("Inventory", "productVariantId", variant.getId()));
        if (inventory.getAvailableQuantity() < requestedQuantity) {
            throw new BusinessRuleException(
                    "Only %d unit(s) available for %s (%s, %s)"
                            .formatted(inventory.getAvailableQuantity(), variant.getProduct().getName(),
                                    variant.getColor(), variant.getSize()));
        }
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItem> activeItems = cart.getItems().stream().filter(i -> !i.isSavedForLater()).toList();
        List<CartItem> savedItems = cart.getItems().stream().filter(CartItem::isSavedForLater).toList();

        List<Long> productIds = cart.getItems().stream()
                .map(i -> i.getProductVariant().getProduct().getId())
                .distinct()
                .toList();
        Map<Long, String> primaryImages = catalogQueryService.resolvePrimaryImages(productIds);

        List<CartItemResponse> activeResponses = activeItems.stream()
                .map(item -> toItemResponse(item, primaryImages))
                .toList();
        List<CartItemResponse> savedResponses = savedItems.stream()
                .map(item -> toItemResponse(item, primaryImages))
                .toList();

        BigDecimal subtotal = activeResponses.stream()
                .map(CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int totalItems = activeResponses.stream().mapToInt(CartItemResponse::getQuantity).sum();

        return CartResponse.builder()
                .items(activeResponses)
                .savedForLater(savedResponses)
                .totalItems(totalItems)
                .subtotal(subtotal)
                .build();
    }

    private CartItemResponse toItemResponse(CartItem item, Map<Long, String> primaryImages) {
        ProductVariant variant = item.getProductVariant();
        Product product = variant.getProduct();
        BigDecimal unitPrice = variant.getEffectivePrice();
        Inventory inventory = inventoryRepository.findByProductVariantId(variant.getId()).orElse(null);
        int available = inventory != null ? inventory.getAvailableQuantity() : 0;

        return CartItemResponse.builder()
                .itemId(item.getId())
                .productId(product.getId())
                .productName(product.getName())
                .slug(product.getSlug())
                .primaryImageUrl(primaryImages.get(product.getId()))
                .variantId(variant.getId())
                .color(variant.getColor())
                .size(variant.getSize())
                .unitPrice(unitPrice)
                .quantity(item.getQuantity())
                .lineTotal(unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())))
                .availableQuantity(available)
                .inStock(available > 0)
                .savedForLater(item.isSavedForLater())
                .build();
    }

    private CartItem findOwnedItem(Cart cart, Long itemId) {
        return cartItemRepository.findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() -> new BadRequestException("Cart item not found"));
    }

    private ProductVariant findVariant(Long variantId) {
        return productVariantRepository.findById(variantId)
                .orElseThrow(() -> ResourceNotFoundException.of("ProductVariant", "id", variantId));
    }
}
