package com.suvastra.ecommerce.cms.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailTemplateRequest {

    @NotBlank(message = "Template code is required")
    private String code;

    @NotBlank(message = "Subject is required")
    private String subject;

    @NotBlank(message = "Body HTML is required")
    private String bodyHtml;

    private boolean active = true;
}
