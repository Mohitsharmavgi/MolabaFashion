package com.suvastra.ecommerce.settings;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.settings.dto.SettingRequest;
import com.suvastra.ecommerce.settings.dto.SettingResponse;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/settings")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('SETTINGS_MANAGE')")
@Tag(name = "Settings", description = "[Admin] System-wide key/value settings (shipping, GST default, support contacts, etc.)")
public class SettingController {

    private final SettingAdminService settingAdminService;

    @GetMapping
    @Operation(summary = "List all settings")
    public ResponseEntity<ApiResponse<List<SettingResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(settingAdminService.listAll()));
    }

    @PostMapping
    @Operation(summary = "Create or update a setting by key")
    public ResponseEntity<ApiResponse<SettingResponse>> upsert(@Valid @RequestBody SettingRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Setting saved successfully", settingAdminService.upsert(request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a setting")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        settingAdminService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Setting deleted successfully"));
    }
}
