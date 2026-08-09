package com.suvastra.ecommerce.catalog.brand;

import com.suvastra.ecommerce.catalog.brand.dto.BrandRequest;
import com.suvastra.ecommerce.catalog.brand.dto.BrandResponse;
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

@RestController
@RequestMapping("/brands")
@RequiredArgsConstructor
@Tag(name = "Brands", description = "Browse brands (public) and manage brands (admin)")
public class BrandController {

    private final BrandService brandService;

    @GetMapping
    @Operation(summary = "List/search active brands (public storefront use)")
    public ResponseEntity<ApiResponse<PageResponse<BrandResponse>>> list(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(brandService.search(search, true, pageable)));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a brand by its slug")
    public ResponseEntity<ApiResponse<BrandResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(brandService.getBySlug(slug)));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyAuthority('BRAND_MANAGE', 'PRODUCT_CREATE', 'PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] List all brands including inactive ones")
    public ResponseEntity<ApiResponse<PageResponse<BrandResponse>>> listAllForAdmin(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(brandService.search(search, false, pageable)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('BRAND_MANAGE')")
    @Operation(summary = "[Admin] Create a brand")
    public ResponseEntity<ApiResponse<BrandResponse>> create(@Valid @RequestBody BrandRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Brand created successfully", brandService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BRAND_MANAGE')")
    @Operation(summary = "[Admin] Update a brand")
    public ResponseEntity<ApiResponse<BrandResponse>> update(
            @PathVariable Long id, @Valid @RequestBody BrandRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Brand updated successfully", brandService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('BRAND_MANAGE')")
    @Operation(summary = "[Admin] Delete a brand")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        brandService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Brand deleted successfully"));
    }
}
