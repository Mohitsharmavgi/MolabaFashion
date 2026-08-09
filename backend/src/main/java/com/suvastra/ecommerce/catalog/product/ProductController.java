package com.suvastra.ecommerce.catalog.product;

import com.suvastra.ecommerce.catalog.product.dto.ProductImageRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductImageResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductSummaryResponse;
import com.suvastra.ecommerce.catalog.product.dto.ProductVariantRequest;
import com.suvastra.ecommerce.catalog.product.dto.ProductVariantResponse;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Browse/search products (public) and manage the catalog (admin)")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Search/filter/sort products for storefront listing pages",
            description = "Supports category/subcategory/brand slugs, gender, price range, color, size, "
                    + "rating, keyword search and the featured/trending/newArrival/bestSeller/festivalSpecial flags. "
                    + "Sort via the standard `sort` param, e.g. sort=basePrice,asc or sort=avgRating,desc.")
    public ResponseEntity<ApiResponse<PageResponse<ProductSummaryResponse>>> search(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String subcategory,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) ProductGender gender,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String color,
            @RequestParam(required = false, name = "variantSize") String size,
            @RequestParam(required = false) BigDecimal minRating,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Boolean featured,
            @RequestParam(required = false) Boolean trending,
            @RequestParam(required = false) Boolean newArrival,
            @RequestParam(required = false) Boolean bestSeller,
            @RequestParam(required = false) Boolean festivalSpecial,
            @PageableDefault(size = 24) Pageable pageable) {

        ProductSearchCriteria criteria = ProductSearchCriteria.builder()
                .categorySlug(category)
                .subcategorySlug(subcategory)
                .brandSlug(brand)
                .gender(gender)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .color(color)
                .size(size)
                .minRating(minRating)
                .keyword(keyword)
                .featured(featured)
                .trending(trending)
                .newArrival(newArrival)
                .bestSeller(bestSeller)
                .festivalSpecial(festivalSpecial)
                .activeOnly(true)
                .build();

        return ResponseEntity.ok(ApiResponse.success(productService.search(criteria, pageable)));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get full product detail (images, variants with stock, tags) by slug")
    public ResponseEntity<ApiResponse<ProductResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(productService.getDetailBySlug(slug)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    @Operation(summary = "[Admin] Create a product with its initial images and variants")
    public ResponseEntity<ApiResponse<ProductResponse>> create(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Product created successfully", productService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] Update a product's details (images/variants managed via their own endpoints)")
    public ResponseEntity<ApiResponse<ProductResponse>> update(
            @PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", productService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    @Operation(summary = "[Admin] Delete a product (fails if it has existing orders)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Product deleted successfully"));
    }

    @PostMapping("/{id}/images")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] Add an image to a product")
    public ResponseEntity<ApiResponse<ProductImageResponse>> addImage(
            @PathVariable Long id, @Valid @RequestBody ProductImageRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Image added successfully", productService.addImage(id, request)));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] Remove an image from a product")
    public ResponseEntity<ApiResponse<Void>> removeImage(@PathVariable Long id, @PathVariable Long imageId) {
        productService.removeImage(id, imageId);
        return ResponseEntity.ok(ApiResponse.message("Image removed successfully"));
    }

    @PostMapping("/{id}/variants")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] Add a color/size variant to a product (creates its inventory record)")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> addVariant(
            @PathVariable Long id, @Valid @RequestBody ProductVariantRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Variant added successfully", productService.addVariant(id, request)));
    }

    @PutMapping("/variants/{variantId}")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] Update a product variant's details (stock is managed via the Inventory API)")
    public ResponseEntity<ApiResponse<ProductVariantResponse>> updateVariant(
            @PathVariable Long variantId, @Valid @RequestBody ProductVariantRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Variant updated successfully", productService.updateVariant(variantId, request)));
    }

    @DeleteMapping("/variants/{variantId}")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    @Operation(summary = "[Admin] Remove a product variant (fails if it has existing orders)")
    public ResponseEntity<ApiResponse<Void>> removeVariant(@PathVariable Long variantId) {
        productService.removeVariant(variantId);
        return ResponseEntity.ok(ApiResponse.message("Variant removed successfully"));
    }
}
