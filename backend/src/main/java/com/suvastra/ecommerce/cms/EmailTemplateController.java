package com.suvastra.ecommerce.cms;

import com.suvastra.ecommerce.cms.dto.EmailTemplateRequest;
import com.suvastra.ecommerce.cms.dto.EmailTemplateResponse;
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
@RequestMapping("/email-templates")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('EMAIL_TEMPLATE_MANAGE')")
@Tag(name = "Email Templates", description = "[Admin] Manage transactional email templates")
public class EmailTemplateController {

    private final EmailTemplateService emailTemplateService;

    @GetMapping
    @Operation(summary = "List all email templates")
    public ResponseEntity<ApiResponse<List<EmailTemplateResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(emailTemplateService.listAll()));
    }

    @PostMapping
    @Operation(summary = "Create an email template")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> create(@Valid @RequestBody EmailTemplateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Template created successfully", emailTemplateService.create(request)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an email template")
    public ResponseEntity<ApiResponse<EmailTemplateResponse>> update(
            @PathVariable Long id, @Valid @RequestBody EmailTemplateRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Template updated successfully", emailTemplateService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an email template")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        emailTemplateService.delete(id);
        return ResponseEntity.ok(ApiResponse.message("Template deleted successfully"));
    }
}
