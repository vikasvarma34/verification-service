package com.verification.otp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class OtpHasherTest {

    private static final String SECRET_A = base64("TEST-ONLY-SECRET-A-32-BYTES-0001");
    private static final String SECRET_B = base64("TEST-ONLY-SECRET-B-32-BYTES-0002");

    @Test
    void sameInputAndSecretProduceSameDigest() {
        OtpHasher hasher = new OtpHasher(SECRET_A);

        String first = hasher.hash("client-a", "ver-123", "042198");
        String second = hasher.hash("client-a", "ver-123", "042198");

        assertThat(first).isEqualTo(second);
    }

    @Test
    void differentOtpsProduceDifferentDigests() {
        OtpHasher hasher = new OtpHasher(SECRET_A);

        assertThat(hasher.hash("client-a", "ver-123", "042198"))
                .isNotEqualTo(hasher.hash("client-a", "ver-123", "042199"));
    }

    @Test
    void differentVerificationIdsProduceDifferentDigests() {
        OtpHasher hasher = new OtpHasher(SECRET_A);

        assertThat(hasher.hash("client-a", "ver-123", "042198"))
                .isNotEqualTo(hasher.hash("client-a", "ver-456", "042198"));
    }

    @Test
    void differentClientIdsProduceDifferentDigests() {
        OtpHasher hasher = new OtpHasher(SECRET_A);

        String digestA = hasher.hash("client-a", "ver-123", "042198");
        String digestB = hasher.hash("client-b", "ver-123", "042198");

        assertThat(digestA).isNotEqualTo(digestB);
        assertThat(hasher.verify("client-b", "ver-123", "042198", digestA)).isFalse();
    }

    @Test
    void differentSecretsProduceDifferentDigests() {
        OtpHasher hasherA = new OtpHasher(SECRET_A);
        OtpHasher hasherB = new OtpHasher(SECRET_B);

        assertThat(hasherA.hash("client-a", "ver-123", "042198"))
                .isNotEqualTo(hasherB.hash("client-a", "ver-123", "042198"));
    }

    @Test
    void encodesInputsUnambiguously() {
        OtpHasher hasher = new OtpHasher(SECRET_A);

        assertThat(hasher.hash("client:1", "2|ver", "345678"))
                .isNotEqualTo(hasher.hash("client", "1:2|ver", "345678"));
        assertThat(hasher.hash("client-a", "ver:12", "345678"))
                .isNotEqualTo(hasher.hash("client-a", "ver", "12:345678"));
    }

    @Test
    void verifiesCorrectAndIncorrectOtps() {
        OtpHasher hasher = new OtpHasher(SECRET_A);
        String digest = hasher.hash("client-a", "ver-123", "007341");

        assertThat(hasher.verify("client-a", "ver-123", "007341", digest)).isTrue();
        assertThat(hasher.verify("client-a", "ver-123", "007342", digest)).isFalse();
        assertThat(hasher.verify("client-a", "ver-999", "007341", digest)).isFalse();
        assertThat(hasher.verify("client-b", "ver-123", "007341", digest)).isFalse();
        assertThat(hasher.verify("client-a", "ver-123", "007341", "not-valid-base64!!!")).isFalse();
        assertThat(hasher.verify("client-a", "ver-123", "007341", null)).isFalse();
    }

    @Test
    void rejectsMissingSecret() {
        assertThatThrownBy(() -> new OtpHasher(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OTP_HMAC_SECRET");

        assertThatThrownBy(() -> new OtpHasher(""))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OTP_HMAC_SECRET");

        assertThatThrownBy(() -> new OtpHasher("   "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("OTP_HMAC_SECRET");
    }

    @Test
    void rejectsMalformedBase64Secret() {
        assertThatThrownBy(() -> new OtpHasher("!!!not-base64!!!"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base64");
    }

    @Test
    void rejectsTooShortSecret() {
        String thirtyOneBytes = Base64.getEncoder().encodeToString(new byte[31]);

        assertThatThrownBy(() -> new OtpHasher(thirtyOneBytes))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    private static String base64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
