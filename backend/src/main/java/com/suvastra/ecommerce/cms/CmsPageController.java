package com.suvastra.ecommerce.cms;

import com.suvastra.ecommerce.cms.dto.CmsPageRequest;
import com.suvastra.ecommerce.cms.dto.CmsPageResponse;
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
@RequestMapping("/cms")
@RequiredArgsConstructor
@Tag(name = "CMS Pages", description = "Static content pages (About Us, FAQ, Privacy Policy, Terms, Return Policy)")
public class CmsPageController {

    private final CmsPageService cmsPageService;

    @GetMapping("/{slug}")
    @Operation(summary = "Get a published CMS page by slug")
    public ResponseEntity<ApiResponse<CmsPageResponse>> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.getPublishedBySlug(slug)));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('CMS_MANAGE')")
    @Operation(summary = "[Admin] List all CMS pages including unpublished ones")
    public ResponseEntity<ApiResponse<List<CmsPageResponse>>> listAllForAdmin() {
        return ResponseEntity.ok(ApiResponse.success(cmsPageService.listAllForAdmin()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CMS_MANAGE')")
    @Operation(summary = "[Admin] Create a CMS page")
    public ResponseEntity<ApiResponse<CmsPageResponse>> create(@Valid @RequestBody CmsPageRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Page created successfully", cmsPageService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CMS_MANAGE')")
    @Operation(summary = "[Admin] Update a CMS page")
    public ResponseEntity<ApiResponse<CmsPageResponse>> update(
            @PathVariable Long id, @Valid @RequestBody CmsPageRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Page updated successfully", cmsPageService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CMS_MANAGE')")
    @Operation(summary = "[Admin] Delete a CMS page")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        cmsPageService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Page deleted successfully"));
    }
}
