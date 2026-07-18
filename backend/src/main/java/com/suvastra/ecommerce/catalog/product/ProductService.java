package com.suvastra.ecommerce.catalog.product;

import com.suvastra.ecommerce.catalog.brand.Brand;
import com.suvastra.ecommerce.catalog.brand.BrandRepository;
import com.suvastra.ecommerce.catalog.category.Category;
import com.suvastra.ecommerce.catalog.category.CategoryRepository;
import com.suvastra.ecommerce.catalog.inventory.InventoryService;
import com.suvastra.ecommerce.catalog.product.dto.ProductImageRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductImageResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductSummaryResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductVariantRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductVariantResponse;
import com.suvastra.ecommerce.catalog.subcategory.Subcategory;
import com.suvastra.ecommerce.catalog.subcategory.SubcategoryRepository;
import com.suvastra.ecommerce.common.dto.PageResponse;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final BrandRepository brandRepository;
    private final ProductMapper productMapper;
    private final InventoryService inventoryService;

    @Transactional(readOnly = true)
    public PageResponse<ProductSummaryResponse> search(ProductSearchCriteria criteria, Pageable pageable) {
        Page<Product> page = productRepository.findAll(ProductSpecifications.fromCriteria(criteria), pageable);
        List<Product> products = page.getContent();
        List<Long> productIds = products.stream().map(Product::getId).toList();

        Map<Long, String> primaryImageByProduct = resolvePrimaryImages(productIds);
        Set<Long> inStockProductIds = productIds.isEmpty()
                ? Set.of()
                : new HashSet<>(productVariantRepository.findProductIdsInStock(productIds));

        List<ProductSummaryResponse> content = products.stream().map(product -> {
            ProductSummaryResponse summary = productMapper.toSummaryResponse(product);
            summary.setPrimaryImageUrl(primaryImageByProduct.get(product.getId()));
            summary.setInStock(inStockProductIds.contains(product.getId()));
            return summary;
        }).toList();

        return PageResponse.from(page, content);
    }

    @Transactional(readOnly = true)
    public ProductResponse getDetailBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", "slug", slug));
        return toFullResponse(product);
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("A product with SKU '%s' already exists".formatted(request.getSku()));
        }

        Product product = Product.builder()
                .name(request.getName())
                .slug(generateUniqueSlug(request.getName()))
                .description(request.getDescription())
                .shortDescription(request.getShortDescription())
                .category(findCategory(request.getCategoryId()))
                .subcategory(request.getSubcategoryId() != null ? findSubcategory(request.getSubcategoryId()) : null)
                .brand(request.getBrandId() != null ? findBrand(request.getBrandId()) : null)
                .gender(request.getGender())
                .basePrice(request.getBasePrice())
                .discountPercentage(request.getDiscountPercentage())
                .gstRate(request.getGstRate())
                .sku(request.getSku())
                .barcode(request.getBarcode())
                .material(request.getMaterial())
                .careInstructions(request.getCareInstructions())
                .featured(request.isFeatured())
                .trending(request.isTrending())
                .newArrival(request.isNewArrival())
                .bestSeller(request.isBestSeller())
                .festivalSpecial(request.isFestivalSpecial())
                .active(request.isActive())
                .metaTitle(request.getMetaTitle())
                .metaDescription(request.getMetaDescription())
                .metaKeywords(request.getMetaKeywords())
                .tags(request.getTags() != null ? new HashSet<>(request.getTags()) : new HashSet<>())
                .build();
        product = productRepository.save(product);

        if (request.getImages() != null) {
            for (ProductImageRequest imageRequest : request.getImages()) {
                attachImage(product, imageRequest, null);
            }
        }
        if (request.getVariants() != null) {
            for (ProductVariantRequest variantRequest : request.getVariants()) {
                attachVariant(product, variantRequest);
            }
        }

        return toFullResponse(product);
    }

    /** Updates the product's own scalar fields. Images and variants are managed via their dedicated endpoints. */
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findById(id);

        if (!product.getSku().equals(request.getSku()) && productRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("A product with SKU '%s' already exists".formatted(request.getSku()));
        }
        if (!product.getName().equalsIgnoreCase(request.getName())) {
            product.setSlug(generateUniqueSlug(request.getName()));
        }

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setShortDescription(request.getShortDescription());
        product.setCategory(findCategory(request.getCategoryId()));
        product.setSubcategory(request.getSubcategoryId() != null ? findSubcategory(request.getSubcategoryId()) : null);
        product.setBrand(request.getBrandId() != null ? findBrand(request.getBrandId()) : null);
        product.setGender(request.getGender());
        product.setBasePrice(request.getBasePrice());
        product.setDiscountPercentage(request.getDiscountPercentage());
        product.setGstRate(request.getGstRate());
        product.setSku(request.getSku());
        product.setBarcode(request.getBarcode());
        product.setMaterial(request.getMaterial());
        product.setCareInstructions(request.getCareInstructions());
        product.setFeatured(request.isFeatured());
        product.setTrending(request.isTrending());
        product.setNewArrival(request.isNewArrival());
        product.setBestSeller(request.isBestSeller());
        product.setFestivalSpecial(request.isFestivalSpecial());
        product.setActive(request.isActive());
        product.setMetaTitle(request.getMetaTitle());
        product.setMetaDescription(request.getMetaDescription());
        product.setMetaKeywords(request.getMetaKeywords());
        product.setTags(request.getTags() != null ? new HashSet<>(request.getTags()) : new HashSet<>());

        return toFullResponse(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        productRepository.delete(findById(id));
    }

    @Transactional
    public ProductImageResponse addImage(Long productId, ProductImageRequest request) {
        Product product = findById(productId);
        ProductImage image = attachImage(product, request, null);
        return productMapper.toImageResponse(image);
    }

    @Transactional
    public void removeImage(Long productId, Long imageId) {
        Product product = findById(productId);
        ProductImage image = product.getImages().stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> ResourceNotFoundException.of("ProductImage", "id", imageId));
        product.getImages().remove(image);
        productImageRepository.delete(image);
    }

    @Transactional
    public ProductVariantResponse addVariant(Long productId, ProductVariantRequest request) {
        Product product = findById(productId);
        ProductVariant variant = attachVariant(product, request);
        return toVariantResponse(variant);
    }

    @Transactional
    public ProductVariantResponse updateVariant(Long variantId, ProductVariantRequest request) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> ResourceNotFoundException.of("ProductVariant", "id", variantId));

        if (request.getSku() != null && !request.getSku().equals(variant.getSku())
                && productVariantRepository.existsBySku(request.getSku())) {
            throw new BadRequestException("A variant with SKU '%s' already exists".formatted(request.getSku()));
        }

        variant.setColor(request.getColor());
        variant.setColorHex(request.getColorHex());
        variant.setSize(request.getSize());
        if (request.getSku() != null) {
            variant.setSku(request.getSku());
        }
        variant.setBarcode(request.getBarcode());
        variant.setPriceOverride(request.getPriceOverride());
        variant.setActive(request.isActive());

        return toVariantResponse(productVariantRepository.save(variant));
    }

    @Transactional
    public void removeVariant(Long variantId) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> ResourceNotFoundException.of("ProductVariant", "id", variantId));
        productVariantRepository.delete(variant);
    }

    private ProductImage attachImage(Product product, ProductImageRequest request, ProductVariant variant) {
        ProductImage image = ProductImage.builder()
                .product(product)
                .variant(variant)
                .imageUrl(request.getImageUrl())
                .altText(request.getAltText())
                .displayOrder(request.getDisplayOrder())
                .primary(request.isPrimary())
                .build();
        image = productImageRepository.save(image);
        product.getImages().add(image);
        return image;
    }

    private ProductVariant attachVariant(Product product, ProductVariantRequest request) {
        String sku = (request.getSku() == null || request.getSku().isBlank())
                ? generateVariantSku(product.getSku(), request.getColor(), request.getSize())
                : request.getSku();
        if (productVariantRepository.existsBySku(sku)) {
            throw new BadRequestException("A variant with SKU '%s' already exists".formatted(sku));
        }

        ProductVariant variant = ProductVariant.builder()
                .product(product)
                .color(request.getColor())
                .colorHex(request.getColorHex())
                .size(request.getSize())
                .sku(sku)
                .barcode(request.getBarcode())
                .priceOverride(request.getPriceOverride())
                .active(request.isActive())
                .build();
        variant = productVariantRepository.save(variant);
        product.getVariants().add(variant);

        variant.setInventory(inventoryService.createForVariant(variant, request.getInitialStock()));
        return variant;
    }

    private String generateVariantSku(String productSku, String color, String size) {
        String suffix = (SlugUtil.toSlug(color) + "-" + SlugUtil.toSlug(size)).toUpperCase();
        return "%s-%s".formatted(productSku, suffix);
    }

    private ProductResponse toFullResponse(Product product) {
        ProductResponse response = productMapper.toResponse(product);
        response.setImages(product.getImages().stream().map(productMapper::toImageResponse).toList());
        response.setVariants(product.getVariants().stream().map(this::toVariantResponse).toList());
        response.setTags(product.getTags());
        return response;
    }

    private ProductVariantResponse toVariantResponse(ProductVariant variant) {
        int stock = variant.getInventory() != null ? variant.getInventory().getQuantity() : 0;
        int available = variant.getInventory() != null ? variant.getInventory().getAvailableQuantity() : 0;
        return ProductVariantResponse.builder()
                .id(variant.getId())
                .color(variant.getColor())
                .colorHex(variant.getColorHex())
                .size(variant.getSize())
                .sku(variant.getSku())
                .priceOverride(variant.getPriceOverride())
                .effectivePrice(variant.getEffectivePrice())
                .active(variant.isActive())
                .stockQuantity(stock)
                .availableQuantity(available)
                .inStock(available > 0)
                .build();
    }

    private Map<Long, String> resolvePrimaryImages(List<Long> productIds) {
        if (productIds.isEmpty()) {
            return Map.of();
        }
        List<ProductImage> images = productImageRepository.findByProductIdInOrderByDisplayOrderAsc(productIds);
        Map<Long, String> result = new HashMap<>();
        Map<Long, List<ProductImage>> grouped = images.stream()
                .collect(Collectors.groupingBy(img -> img.getProduct().getId()));
        grouped.forEach((productId, imgs) -> {
            String url = imgs.stream().filter(ProductImage::isPrimary).findFirst()
                    .or(() -> imgs.stream().findFirst())
                    .map(ProductImage::getImageUrl)
                    .orElse(null);
            result.put(productId, url);
        });
        return result;
    }

    private String generateUniqueSlug(String name) {
        String baseSlug = SlugUtil.toSlug(name);
        String candidate = baseSlug;
        int suffix = 1;
        while (productRepository.existsBySlug(candidate)) {
            candidate = SlugUtil.withSuffix(baseSlug, suffix++);
        }
        return candidate;
    }

    private Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Product", "id", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", "id", id));
    }

    private Subcategory findSubcategory(Long id) {
        return subcategoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Subcategory", "id", id));
    }

    private Brand findBrand(Long id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Brand", "id", id));
    }
}
