package com.pii.shieldservice.domain;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class PIIValidationTest {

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

    private Set<ConstraintViolation<PII>> validate(PII pii) {
        return validator.validate(pii);
    }

    @Test
    @DisplayName("a fully populated, well-formed PII has no violations")
    void whenAllFieldsCorrectThenValidationSucceeds() {
        var pii = new PII("pii-001", "4111111111111111", "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii)).isEmpty();
    }

    @Test
    @DisplayName("a blank ID is rejected")
    void whenIdIsBlankThenValidationFails() {
        var pii = new PII("", "4111111111111111", "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii))
                .extracting(ConstraintViolation::getMessage)
                .contains("The PII ID must be defined.");
    }

    @Test
    @DisplayName("a null ID is rejected")
    void whenIdIsNullThenValidationFails() {
        var pii = new PII(null, "4111111111111111", "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii)).isNotEmpty();
    }

    @ParameterizedTest(name = "card number {0} is accepted")
    @ValueSource(strings = {
            "4111111111111111",   // Visa, 16 digits
            "4222222222222",      // Visa, 13 digits
            "5105105105105100",   // Mastercard 51-55 range
            "2221000000000009",   // Mastercard 2-series range
            "6759649826438453"    // Maestro
    })
    void whenCardNumberIsValidThenValidationSucceeds(String cardNumber) {
        var pii = new PII("pii-001", cardNumber, "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii)).isEmpty();
    }

    @ParameterizedTest(name = "card number \"{0}\" is rejected")
    @ValueSource(strings = {
            "1234567890123456",   // unknown scheme
            "411111111111111",    // Visa with wrong length (15 digits)
            "4111-1111-1111-1111", // separators not allowed
            "not-a-card-number"
    })
    void whenCardNumberIsInvalidThenValidationFails(String cardNumber) {
        var pii = new PII("pii-001", cardNumber, "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii))
                .extracting(ConstraintViolation::getMessage)
                .contains("The card number must be a valid format.");
    }

    @Test
    @DisplayName("a null card number is rejected")
    void whenCardNumberIsNullThenValidationFails() {
        var pii = new PII("pii-001", null, "12345678", "12-34-56", "65-43-21");

        assertThat(validate(pii)).isNotEmpty();
    }

    @ParameterizedTest(name = "account number {0} is accepted")
    @ValueSource(strings = {"1234567", "12345678"})
    void whenAccountNumberIsValidThenValidationSucceeds(String accountNumber) {
        var pii = new PII("pii-001", "4111111111111111", accountNumber, "12-34-56", "65-43-21");

        assertThat(validate(pii)).isEmpty();
    }

    @ParameterizedTest(name = "account number \"{0}\" is rejected")
    @ValueSource(strings = {"123456", "123456789", "1234567a", "abcdefgh"})
    void whenAccountNumberIsInvalidThenValidationFails(String accountNumber) {
        var pii = new PII("pii-001", "4111111111111111", accountNumber, "12-34-56", "65-43-21");

        assertThat(validate(pii)).isNotEmpty();
    }

    @ParameterizedTest(name = "sort code \"{0}\" is accepted")
    @ValueSource(strings = {"12-34-56", "12 34 56", "123456"})
    void whenSortCodeIsValidThenValidationSucceeds(String sortCode) {
        var pii = new PII("pii-001", "4111111111111111", "12345678", sortCode, "65-43-21");

        assertThat(validate(pii)).isEmpty();
    }

    @ParameterizedTest(name = "sort code \"{0}\" is rejected")
    @ValueSource(strings = {"12-34-5", "12/34/56", "1-234-56", "ab-cd-ef"})
    void whenSortCodeIsInvalidThenValidationFails(String sortCode) {
        var pii = new PII("pii-001", "4111111111111111", "12345678", sortCode, "65-43-21");

        assertThat(validate(pii))
                .extracting(ConstraintViolation::getMessage)
                .contains("The sort code must be a valid format.");
    }

    @ParameterizedTest(name = "policy number \"{0}\" is accepted")
    @ValueSource(strings = {"65-43-21", "65 43 21", "654321"})
    void whenPolicyNumberIsValidThenValidationSucceeds(String policyNumber) {
        var pii = new PII("pii-001", "4111111111111111", "12345678", "12-34-56", policyNumber);

        assertThat(validate(pii)).isEmpty();
    }

    @ParameterizedTest(name = "policy number \"{0}\" is rejected")
    @ValueSource(strings = {"65-43-2", "65/43/21", "policy"})
    void whenPolicyNumberIsInvalidThenValidationFails(String policyNumber) {
        var pii = new PII("pii-001", "4111111111111111", "12345678", "12-34-56", policyNumber);

        assertThat(validate(pii)).isNotEmpty();
    }

    @Test
    @DisplayName("every violation is reported when all fields are invalid")
    void whenAllFieldsInvalidThenAllViolationsReported() {
        var pii = new PII("", "bad-card", "bad-account", "bad-sort", "bad-policy");

        assertThat(validate(pii))
                .extracting(violation -> violation.getPropertyPath().toString())
                .contains("id", "cardNumber", "accountNumber", "sortCode", "policyNumber");
    }

}
