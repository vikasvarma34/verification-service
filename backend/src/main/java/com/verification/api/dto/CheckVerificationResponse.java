package com.verification.api.dto;

import com.verification.domain.ChallengeStatus;

public record CheckVerificationResponse(
        String verificationId,
        ChallengeStatus status,
        boolean verified,
        int attemptsRemaining
) {
}
