package com.verification.otp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.verification.domain.VerificationChannel;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class DestinationFingerprinterTest {

    private static final String DEST_SECRET_A = base64("TEST-ONLY-DEST-SECRET-A-32BYTES!");
    private static final String DEST_SECRET_B = base64("TEST-ONLY-DEST-SECRET-B-32BYTES!");
    private static final String OTP_SECRET = base64("TEST-ONLY-OTP-SECRET-32BYTES-001");

    @Test
    void emailFingerprintIsDeterministicAndCanonical() {
        DestinationFingerprinter fingerprinter = new DestinationFingerprinter(DEST_SECRET_A, OTP_SECRET);

        String first = fingerprinter.fingerprint(VerificationChannel.EMAIL, "User@Example.COM");
        String second = fingerprinter.fingerprint(VerificationChannel.EMAIL, "  user@example.com  ");

        assertThat(first).isEqualTo(second);
    }

    @Test
    void smsFingerprintIsDeterministicAndTrimmed() {
        DestinationFingerprinter fingerprinter = new DestinationFingerprinter(DEST_SECRET_A, OTP_SECRET);

        String first = fingerprinter.fingerprint(VerificationChannel.SMS, "+14155552671");
        String second = fingerprinter.fingerprint(VerificationChannel.SMS, "  +14155552671  ");

        assertThat(first).isEqualTo(second);
    }

    @Test
    void differentChannelsProduceDifferentFingerprints() {
        DestinationFingerprinter fingerprinter = new DestinationFingerprinter(DEST_SECRET_A, OTP_SECRET);

        assertThat(fingerprinter.fingerprint(VerificationChannel.EMAIL, "same-value"))
                .isNotEqualTo(fingerprinter.fingerprint(VerificationChannel.SMS, "same-value"));
    }

    @Test
    void differentSecretsProduceDifferentFingerprints() {
        DestinationFingerprinter fpA = new DestinationFingerprinter(DEST_SECRET_A, OTP_SECRET);
        DestinationFingerprinter fpB = new DestinationFingerprinter(DEST_SECRET_B, OTP_SECRET);

        assertThat(fpA.fingerprint(VerificationChannel.EMAIL, "user@example.com"))
                .isNotEqualTo(fpB.fingerprint(VerificationChannel.EMAIL, "user@example.com"));
    }

    @Test
    void rejectsReusingOtpSecret() {
        assertThatThrownBy(() -> new DestinationFingerprinter(OTP_SECRET, OTP_SECRET))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("distinct from OTP_HMAC_SECRET");
    }

    @Test
    void rejectsMissingMalformedAndShortDestinationSecrets() {
        assertThatThrownBy(() -> new DestinationFingerprinter("", OTP_SECRET))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("DESTINATION_HMAC_SECRET");

        assertThatThrownBy(() -> new DestinationFingerprinter("!!!not-base64!!!", OTP_SECRET))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Base64");

        String thirtyOneBytes = Base64.getEncoder().encodeToString(new byte[31]);
        assertThatThrownBy(() -> new DestinationFingerprinter(thirtyOneBytes, OTP_SECRET))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("32 bytes");
    }

    private static String base64(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }
}
