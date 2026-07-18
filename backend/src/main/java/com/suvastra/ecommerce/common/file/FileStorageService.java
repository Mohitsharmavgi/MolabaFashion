package com.suvastra.ecommerce.common.file;

import com.suvastra.ecommerce.common.exception.BadRequestException;
import com.suvastra.ecommerce.common.exception.ResourceNotFoundException;
import com.suvastra.ecommerce.common.file.dto.FileUploadResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif");
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;

    private final FileStorageProperties properties;

    public FileUploadResponse store(MultipartFile file, String subfolder) {
        validate(file);

        String extension = extractExtension(file.getOriginalFilename());
        String storedName = "%s.%s".formatted(UUID.randomUUID(), extension);

        Path targetDir = resolveSubfolder(subfolder);
        try {
            Files.createDirectories(targetDir);
            Path targetPath = targetDir.resolve(storedName).normalize();
            if (!targetPath.getParent().equals(targetDir)) {
                throw new BadRequestException("Invalid file path");
            }
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("Failed to store uploaded file", e);
            throw new BadRequestException("Failed to store uploaded file: " + e.getMessage());
        }

        String url = "%s/%s/%s".formatted(properties.getBaseUrl(), subfolder, storedName);
        return FileUploadResponse.builder()
                .fileName(storedName)
                .url(url)
                .contentType(file.getContentType())
                .sizeBytes(file.getSize())
                .build();
    }

    public Resource loadAsResource(String subfolder, String fileName) {
        try {
            Path filePath = resolveSubfolder(subfolder).resolve(fileName).normalize();
            if (!filePath.startsWith(resolveSubfolder(subfolder))) {
                throw new BadRequestException("Invalid file path");
            }
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw ResourceNotFoundException.of("File", "name", fileName);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw ResourceNotFoundException.of("File", "name", fileName);
        }
    }

    private Path resolveSubfolder(String subfolder) {
        String safeSubfolder = subfolder.replaceAll("[^a-zA-Z0-9_-]", "");
        return Paths.get(properties.getDirectory()).toAbsolutePath().normalize().resolve(safeSubfolder);
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Uploaded file must not be empty");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new BadRequestException("File size must not exceed 10MB");
        }
        String extension = extractExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new BadRequestException("Unsupported file type. Allowed: " + ALLOWED_EXTENSIONS);
        }
    }

    private String extractExtension(String originalFilename) {
        String cleaned = StringUtils.cleanPath(originalFilename == null ? "" : originalFilename);
        int dotIndex = cleaned.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == cleaned.length() - 1) {
            throw new BadRequestException("File must have a valid extension");
        }
        return cleaned.substring(dotIndex + 1);
    }
}
