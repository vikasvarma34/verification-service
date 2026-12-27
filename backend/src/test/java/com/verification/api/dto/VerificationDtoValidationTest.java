package com.verification.api.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.verification.domain.VerificationChannel;
import com.verification.domain.VerificationPurpose;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class VerificationDtoValidationTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void acceptsValidEmailAndSmsCreateRequests() {
        var emailReq = new CreateVerificationRequest(
                VerificationChannel.EMAIL,
                VerificationPurpose.CONTACT_VERIFICATION,
                "user@example.com");
        var smsReq = new CreateVerificationRequest(
                VerificationChannel.SMS,
                VerificationPurpose.CONTACT_VERIFICATION,
                "+14155552671");

        assertThat(validator.validate(emailReq)).isEmpty();
        assertThat(validator.validate(smsReq)).isEmpty();
    }

    @Test
    void rejectsInvalidDestinationsForChannel() {
        var badEmail = new CreateVerificationRequest(
                VerificationChannel.EMAIL,
                VerificationPurpose.CONTACT_VERIFICATION,
                "not-an-email");
        var badSms = new CreateVerificationRequest(
                VerificationChannel.SMS,
                VerificationPurpose.CONTACT_VERIFICATION,
                "555-1234");
        var nullChannel = new CreateVerificationRequest(
                null,
                VerificationPurpose.CONTACT_VERIFICATION,
                "user@example.com");

        assertThat(validator.validate(badEmail)).isNotEmpty();
        assertThat(validator.validate(badSms)).isNotEmpty();
        assertThat(validator.validate(nullChannel)).isNotEmpty();
    }

    @Test
    void validatesSixAsciiDigitsAndPreservesLeadingZeros() {
        var leadingZero = new CheckVerificationRequest("ver-123", "007341");
        assertThat(leadingZero.code()).isEqualTo("007341");
        assertThat(validator.validate(leadingZero)).isEmpty();

        assertThat(validator.validate(new CheckVerificationRequest("ver-123", "12345"))).isNotEmpty();
        assertThat(validator.validate(new CheckVerificationRequest("ver-123", "1234567"))).isNotEmpty();
        assertThat(validator.validate(new CheckVerificationRequest("ver-123", "12a456"))).isNotEmpty();
        assertThat(validator.validate(new CheckVerificationRequest("ver-123", "١٢٣٤٥٦"))).isNotEmpty();
        assertThat(validator.validate(new CheckVerificationRequest(" ", "007341"))).isNotEmpty();
    }

    @Test
    void validatesResendVerificationRequest() {
        assertThat(validator.validate(new ResendVerificationRequest("ver-123"))).isEmpty();
        assertThat(validator.validate(new ResendVerificationRequest(""))).isNotEmpty();
    }
}
