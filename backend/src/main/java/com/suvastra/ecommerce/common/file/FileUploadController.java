package com.suvastra.ecommerce.common.file;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.common.file.dto.FileUploadResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
@Tag(name = "File Upload", description = "Generic image upload/serving APIs used across avatars, products, reviews & banners")
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/{subfolder}/upload")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Upload an image to a given subfolder (e.g. avatars, products, reviews, banners)")
    public ResponseEntity<ApiResponse<FileUploadResponse>> upload(
            @PathVariable String subfolder,
            @RequestParam("file") MultipartFile file) {
        FileUploadResponse response = fileStorageService.store(file, subfolder);
        return ResponseEntity.ok(ApiResponse.success("File uploaded successfully", response));
    }

    @GetMapping("/{subfolder}/{fileName}")
    @Operation(summary = "Serve a previously uploaded file")
    public ResponseEntity<Resource> serve(@PathVariable String subfolder, @PathVariable String fileName) {
        Resource resource = fileStorageService.loadAsResource(subfolder, fileName);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}
