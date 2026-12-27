package com.verification.api.dto;

import com.verification.domain.ChallengeStatus;
import com.verification.domain.DeliveryStatus;
import java.time.Instant;

public record CreateVerificationResponse(
        String verificationId,
        ChallengeStatus status,
        DeliveryStatus deliveryStatus,
        String maskedDestination,
        Instant expiresAt,
        int resendAvailableInSeconds
) {
}
