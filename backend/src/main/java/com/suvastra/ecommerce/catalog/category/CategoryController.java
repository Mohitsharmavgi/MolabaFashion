package com.suvastra.ecommerce.catalog.category;

import com.suvastra.ecommerce.catalog.category.dto.CategoryRequest;
import com.suvastra.ecommerce.catalog.category.dto.CategoryResponse;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Browse the category/subcategory tree (public mega-menu) and manage categories (admin)")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Get the full active category + subcategory tree (used by the header mega-menu)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> getMegaMenuTree() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getMegaMenuTree()));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get a category by its slug")
    public ResponseEntity<ApiResponse<CategoryResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.getBySlug(slug)));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAnyAuthority('CATEGORY_MANAGE', 'PRODUCT_CREATE', 'PRODUCT_UPDATE')")
    @Operation(summary = "[Admin] List all categories including inactive ones (flat, no subcategories)")
    public ResponseEntity<ApiResponse<List<CategoryResponse>>> listAllForAdmin() {
        return ResponseEntity.ok(ApiResponse.success(categoryService.listAllForAdmin()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Create a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Category created successfully", categoryService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Update a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Category updated successfully", categoryService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CATEGORY_MANAGE')")
    @Operation(summary = "[Admin] Delete a category")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Category deleted successfully"));
    }
}
