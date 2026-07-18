package com.suvastra.ecommerce.review.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReportReviewRequest {

    @NotBlank(message = "Reason is required")
    private String reason;
}
