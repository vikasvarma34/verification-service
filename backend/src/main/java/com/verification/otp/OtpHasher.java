package com.verification.otp;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Objects;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class OtpHasher {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final String FORMAT_VERSION = "otp-v1";
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKeySpec secretKeySpec;

    public OtpHasher(@Value("${verification.otp.hmac-secret:}") String base64Secret) {
        byte[] keyBytes = decodeAndValidateSecret("OTP_HMAC_SECRET", base64Secret);
        this.secretKeySpec = new SecretKeySpec(keyBytes, HMAC_ALGORITHM);
    }

    public String hash(String clientId, String verificationId, String otp) {
        requireNonBlank(clientId, "clientId");
        requireNonBlank(verificationId, "verificationId");
        requireNonBlank(otp, "otp");

        byte[] digest = computeDigest(clientId, verificationId, otp);
        return Base64.getEncoder().encodeToString(digest);
    }

    public boolean verify(String clientId, String verificationId, String otp, String expectedDigestBase64) {
        if (isBlank(clientId) || isBlank(verificationId) || isBlank(otp) || isBlank(expectedDigestBase64)) {
            return false;
        }

        byte[] expectedDigest;
        try {
            expectedDigest = Base64.getDecoder().decode(expectedDigestBase64);
        } catch (IllegalArgumentException ex) {
            return false;
        }

        byte[] actualDigest = computeDigest(clientId, verificationId, otp);
        return MessageDigest.isEqual(actualDigest, expectedDigest);
    }

    private byte[] computeDigest(String clientId, String verificationId, String otp) {
        try {
            // Create a fresh Mac per call because javax.crypto.Mac is not thread-safe.
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(secretKeySpec);
            updateLengthPrefixed(mac, FORMAT_VERSION);
            updateLengthPrefixed(mac, clientId);
            updateLengthPrefixed(mac, verificationId);
            updateLengthPrefixed(mac, otp);
            return mac.doFinal();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 digest", ex);
        }
    }

    static byte[] decodeAndValidateSecret(String envVarName, String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException(envVarName + " is required and must not be blank");
        }

        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Secret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException(envVarName + " must be valid Base64", ex);
        }

        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    envVarName + " must decode to at least " + MIN_SECRET_BYTES + " bytes");
        }
        return keyBytes;
    }

    static void updateLengthPrefixed(Mac mac, String value) {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        mac.update((bytes.length + ":").getBytes(StandardCharsets.UTF_8));
        mac.update(bytes);
        mac.update((byte) '|');
    }

    private static void requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
