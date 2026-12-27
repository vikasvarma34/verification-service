package com.verification.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CheckVerificationRequest(
        @NotBlank @Size(max = 128) String verificationId,
        @NotNull @Pattern(regexp = "^[0-9]{6}$", message = "code must be exactly 6 ASCII digits") String code
) {
}
