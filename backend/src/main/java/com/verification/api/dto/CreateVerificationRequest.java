package com.verification.api.dto;

import com.verification.domain.VerificationChannel;
import com.verification.domain.VerificationPurpose;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.regex.Pattern;

public record CreateVerificationRequest(
        @NotNull VerificationChannel channel,
        @NotNull VerificationPurpose purpose,
        @NotBlank @Size(max = 254) String destination
) {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern E164_PATTERN = Pattern.compile("^\\+[1-9][0-9]{7,14}$");

    @AssertTrue(message = "destination must match the required format for the selected channel")
    public boolean isDestinationValidForChannel() {
        if (channel == null || destination == null || destination.isBlank()) {
            return true;
        }
        String trimmed = destination.trim();
        return switch (channel) {
            case EMAIL -> EMAIL_PATTERN.matcher(trimmed).matches();
            case SMS -> E164_PATTERN.matcher(trimmed).matches();
        };
    }
}
