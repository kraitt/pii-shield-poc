package com.pii.shieldservice.web;

import java.util.List;
import java.util.Map;

import com.pii.shieldservice.domain.PIIAlreadyExistsException;
import com.pii.shieldservice.domain.PIINotFoundException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PIIControllerAdviceTest {

    private final PIIControllerAdvice advice = new PIIControllerAdvice();

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidException;

    @Mock
    private BindingResult bindingResult;

    @Test
    @DisplayName("PIINotFoundException is translated into its message")
    void whenPIINotFoundThenMessageReturned() {
        String message = advice.piiNotFoundHandler(new PIINotFoundException("pii-001"));

        assertThat(message).isEqualTo("The PII with ID pii-001 was not found.");
    }

    @Test
    @DisplayName("PIIAlreadyExistsException is translated into its message")
    void whenPIIAlreadyExistsThenMessageReturned() {
        String message = advice.piiAlreadyExistsHandler(new PIIAlreadyExistsException("pii-001"));

        assertThat(message).isEqualTo("A PII with ID pii-001 already exists.");
    }

    @Test
    @DisplayName("validation errors are mapped from field name to message")
    void whenValidationFailsThenFieldErrorMapReturned() {
        var idError = new FieldError("pii", "id", "The PII ID must be defined.");
        var cardError = new FieldError("pii", "cardNumber", "The card number must be a valid format.");
        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(List.of(idError, cardError));

        Map<String, String> errors = advice.handleValidationExceptions(methodArgumentNotValidException);

        assertThat(errors).containsExactlyInAnyOrderEntriesOf(Map.of(
                "id", "The PII ID must be defined.",
                "cardNumber", "The card number must be a valid format."));
    }

}
