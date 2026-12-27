package com.verification.otp;

import com.verification.domain.VerificationChannel;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Locale;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DestinationFingerprinter {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String DOMAIN_VERSION_MARKER = "destination-v1";

    private final SecretKeySpec secretKeySpec;

    public DestinationFingerprinter(
            @Value("${verification.destination.hmac-secret:}") String destinationBase64Secret,
            @Value("${verification.otp.hmac-secret:}") String otpBase64Secret) {
        byte[] destinationKeyBytes = OtpHasher.decodeAndValidateSecret(
                "DESTINATION_HMAC_SECRET", destinationBase64Secret);
        byte[] otpKeyBytes = OtpHasher.decodeAndValidateSecret(
                "OTP_HMAC_SECRET", otpBase64Secret);

        if (MessageDigest.isEqual(destinationKeyBytes, otpKeyBytes)) {
            throw new IllegalStateException(
                    "DESTINATION_HMAC_SECRET must be distinct from OTP_HMAC_SECRET");
        }

        this.secretKeySpec = new SecretKeySpec(destinationKeyBytes, HMAC_ALGORITHM);
    }

    public String fingerprint(VerificationChannel channel, String destination) {
        Objects.requireNonNull(channel, "channel must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        if (destination.isBlank()) {
            throw new IllegalArgumentException("destination must not be blank");
        }

        String canonicalDestination = canonicalize(channel, destination);

        try {
            // Create a fresh Mac per call because javax.crypto.Mac is not thread-safe.
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(secretKeySpec);
            OtpHasher.updateLengthPrefixed(mac, DOMAIN_VERSION_MARKER);
            OtpHasher.updateLengthPrefixed(mac, channel.name());
            OtpHasher.updateLengthPrefixed(mac, canonicalDestination);
            return Base64.getEncoder().encodeToString(mac.doFinal());
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to compute destination HMAC-SHA256 digest", ex);
        }
    }

    static String canonicalize(VerificationChannel channel, String destination) {
        String trimmed = destination.trim();
        return switch (channel) {
            case EMAIL -> trimmed.toLowerCase(Locale.ROOT);
            case SMS -> trimmed;
        };
    }
}
