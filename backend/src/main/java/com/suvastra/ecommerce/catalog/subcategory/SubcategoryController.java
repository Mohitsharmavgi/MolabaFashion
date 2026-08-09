package com.suvastra.ecommerce.catalog.subcategory;

import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryRequest;
import com.suvastra.ecommerce.catalog.subcategory.dto.SubcategoryResponse;
import com.suvastra.ecommerce.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

import java.util.List;

@RestController
@RequestMapping("/subcategories")
@RequiredArgsConstructor
@Tag(name = "Subcategories", description = "Browse subcategories (public) and manage them (admin)")
public class SubcategoryController {

    private final SubcategoryService subcategoryService;

    @GetMapping
    @Operation(summary = "List subcategories for a category (public storefront use)")
    public ResponseEntity<ApiResponse<List<SubcategoryResponse>>> listByCategory(
            @RequestParam Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(subcategoryService.listByCategory(categoryId, true)));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a subcategory by its slug")
    public ResponseEntity<ApiResponse<SubcategoryResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(subcategoryService.getBySlug(slug)));
    }

    @GetMapping("/admin/by-category/{categoryId}")
    @PreAuthorize("hasAnyAuthority('CATEGORY_MANAGE', 'PRODUCT_CREATE', 'PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] List all subcategories for a category including inactive ones")
    public ResponseEntity<ApiResponse<List<SubcategoryResponse>>> listAllByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ApiResponse.success(subcategoryService.listByCategory(categoryId, false)));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Create a subcategory")
    public ResponseEntity<ApiResponse<SubcategoryResponse>> create(@Valid @RequestBody SubcategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Subcategory created successfully", subcategoryService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Update a subcategory")
    public ResponseEntity<ApiResponse<SubcategoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody SubcategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Subcategory updated successfully", subcategoryService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Delete a subcategory")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        subcategoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Subcategory deleted successfully"));
    }
}
