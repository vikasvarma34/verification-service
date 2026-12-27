package com.verification.otp;

import static org.assertj.core.api.Assertions.assertThat;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class OtpGeneratorTest {

    private static final Pattern SIX_ASCII_DIGITS = Pattern.compile("^[0-9]{6}$");

    @Test
    void generatesSixAsciiDigitsAcrossManySamples() {
        OtpGenerator generator = new OtpGenerator();

        for (int i = 0; i < 10_000; i++) {
            String otp = generator.generate();
            assertThat(otp)
                    .hasSize(6)
                    .matches(SIX_ASCII_DIGITS);
        }
    }

    @Test
    void preservesLeadingZerosIndependentlyOfLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-EG"));

            OtpGenerator zeroGenerator = new OtpGenerator(fixedRandom(0));
            assertThat(zeroGenerator.generate()).isEqualTo("000000");

            OtpGenerator leadingZeroGenerator = new OtpGenerator(fixedRandom(42));
            assertThat(leadingZeroGenerator.generate()).isEqualTo("000042");

            OtpGenerator maxGenerator = new OtpGenerator(fixedRandom(999_999));
            assertThat(maxGenerator.generate()).isEqualTo("999999");
        } finally {
            Locale.setDefault(previous);
        }
    }

    private static SecureRandom fixedRandom(int value) {
        return new SecureRandom() {
            @Override
            public int nextInt(int bound) {
                assertThat(bound).isEqualTo(1_000_000);
                return value;
            }
        };
    }
}
