package com.pii.shieldservice.domain;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record PII(
        @NotNull
        @NotBlank(message = "The PII ID must be defined.")
        String id,

        @NotNull
        @NotBlank(message = "The card number must be defined")
        @Pattern(
                regexp = "^(?:4[0-9]{12}(?:[0-9]{3})?|5[1-5][0-9]{14}|"
                        + "(222[1-9]|22[3-9][0-9]|2[3-6][0-9]{2}|"
                        + "27[01][0-9]|2720)[0-9]{12}|"
                        + "(5018|5020|5038|5893|6304|6759|6761|6762|6763)"
                        + "[0-9]{8,15})$",
                message = "The card number must be a valid format.")
        String cardNumber,

        @NotNull
        @NotBlank(message = "The account number must be defined")
        @Pattern(
                regexp = "^[0-9]{7,8}$",
                message = "The card number must be a valid format.")
        String accountNumber,

        @NotNull
        @NotBlank(message = "The sort code number must be defined")
        @Pattern(
                regexp = "^\\d{2}[-\\s]?\\d{2}[-\\s]?\\d{2}$",
                message = "The sort code must be a valid format.")
        String sortCode,

        @NotNull
        @NotBlank(message = "The policy number must be defined")
        @Pattern(
                regexp = "^\\d{2}[-\\s]?\\d{2}[-\\s]?\\d{2}$",
                message = "The policy number must be defined")
        String policyNumber

) {
}
