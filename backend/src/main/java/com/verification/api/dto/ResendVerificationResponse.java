package com.verification.api.dto;

import com.verification.domain.ChallengeStatus;
import com.verification.domain.DeliveryStatus;
import java.time.Instant;

public record ResendVerificationResponse(
        String verificationId,
        ChallengeStatus status,
        DeliveryStatus deliveryStatus,
        Instant expiresAt,
        int resendAvailableInSeconds
) {
}
