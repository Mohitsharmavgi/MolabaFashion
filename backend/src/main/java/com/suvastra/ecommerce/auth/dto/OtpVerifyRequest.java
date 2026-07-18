package com.suvastra.ecommerce.auth.dto;

import com.suvastra.ecommerce.auth.OtpType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OtpVerifyRequest {

    @NotBlank(message = "Target (email or phone) is required")
    private String target;

    @NotBlank(message = "OTP is required")
    private String otp;

    @NotNull(message = "OTP type is required")
    private OtpType type;
}
