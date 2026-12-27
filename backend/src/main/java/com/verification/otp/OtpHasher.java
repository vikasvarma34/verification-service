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
    private static final int MIN_SECRET_BYTES = 32;

    private final SecretKeySpec secretKeySpec;

    public OtpHasher(@Value("${verification.otp.hmac-secret:}") String base64Secret) {
        if (base64Secret == null || base64Secret.isBlank()) {
            throw new IllegalStateException("OTP_HMAC_SECRET is required and must not be blank");
        }

        byte[] keyBytes;
        try {
            keyBytes = Base64.getDecoder().decode(base64Secret);
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("OTP_HMAC_SECRET must be valid Base64", ex);
        }

        if (keyBytes.length < MIN_SECRET_BYTES) {
            throw new IllegalStateException(
                    "OTP_HMAC_SECRET must decode to at least " + MIN_SECRET_BYTES + " bytes");
        }

        this.secretKeySpec = new SecretKeySpec(keyBytes, HMAC_ALGORITHM);
    }

    public String hash(String verificationId, String otp) {
        Objects.requireNonNull(verificationId, "verificationId must not be null");
        Objects.requireNonNull(otp, "otp must not be null");
        if (verificationId.isBlank()) {
            throw new IllegalArgumentException("verificationId must not be blank");
        }
        if (otp.isBlank()) {
            throw new IllegalArgumentException("otp must not be blank");
        }

        byte[] digest = computeDigest(verificationId, otp);
        return Base64.getEncoder().encodeToString(digest);
    }

    public boolean verify(String verificationId, String otp, String expectedDigestBase64) {
        if (verificationId == null || verificationId.isBlank()
                || otp == null || otp.isBlank()
                || expectedDigestBase64 == null || expectedDigestBase64.isBlank()) {
            return false;
        }

        byte[] expectedDigest;
        try {
            expectedDigest = Base64.getDecoder().decode(expectedDigestBase64);
        } catch (IllegalArgumentException ex) {
            return false;
        }

        byte[] actualDigest = computeDigest(verificationId, otp);
        return MessageDigest.isEqual(actualDigest, expectedDigest);
    }

    private byte[] computeDigest(String verificationId, String otp) {
        byte[] verificationIdBytes = verificationId.getBytes(StandardCharsets.UTF_8);
        byte[] otpBytes = otp.getBytes(StandardCharsets.UTF_8);

        try {
            // Create a fresh Mac per call because javax.crypto.Mac is not thread-safe.
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(secretKeySpec);
            mac.update((verificationIdBytes.length + ":").getBytes(StandardCharsets.UTF_8));
            mac.update(verificationIdBytes);
            mac.update((":" + otpBytes.length + ":").getBytes(StandardCharsets.UTF_8));
            return mac.doFinal(otpBytes);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Failed to compute HMAC-SHA256 digest", ex);
        }
    }
}
