package com.suvastra.ecommerce.banner;

import com.suvastra.ecommerce.banner.dto.BannerRequest;
import com.suvastra.ecommerce.banner.dto.BannerResponse;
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
@RequestMapping("/banners")
@RequiredArgsConstructor
@Tag(name = "Banners", description = "Homepage hero/festival/offer banners (public read) and management (admin)")
public class BannerController {

    private final BannerService bannerService;

    @GetMapping("/{position}")
    @Operation(summary = "List active banners for a position (e.g. HERO_SLIDER)")
    public ResponseEntity<ApiResponse<List<BannerResponse>>> listByPosition(@PathVariable BannerPosition position) {
        return ResponseEntity.ok(ApiResponse.success(bannerService.listActiveByPosition(position)));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasAuthority('BANNER_MANAGE')")
    @Operation(summary = "[Admin] List all banners")
    public ResponseEntity<ApiResponse<List<BannerResponse>>> listAllForAdmin() {
        return ResponseEntity.ok(ApiResponse.success(bannerService.listAllForAdmin()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('BANNER_MANAGE')")
    @Operation(summary = "[Admin] Create a banner")
    public ResponseEntity<ApiResponse<BannerResponse>> create(@Valid @RequestBody BannerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Banner created successfully", bannerService.create(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('BANNER_MANAGE')")
    @Operation(summary = "[Admin] Update a banner")
    public ResponseEntity<ApiResponse<BannerResponse>> update(
            @PathVariable Long id, @Valid @RequestBody BannerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Banner updated successfully", bannerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('BANNER_MANAGE')")
    @Operation(summary = "[Admin] Delete a banner")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Banner deleted successfully"));
    }
}
