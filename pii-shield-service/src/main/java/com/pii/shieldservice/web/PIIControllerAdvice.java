package com.pii.shieldservice.web;

import java.util.HashMap;
import java.util.Map;

import com.pii.shieldservice.domain.PIIAlreadyExistsException;
import com.pii.shieldservice.domain.PIINotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public final class PIIControllerAdvice {

    @ExceptionHandler(PIINotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    String piiNotFoundHandler(final PIINotFoundException ex) {
        return ex.getMessage();
    }

    @ExceptionHandler(PIIAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    String piiAlreadyExistsHandler(final PIIAlreadyExistsException ex) {
        return ex.getMessage();
    }

    /**
     * Builds a map of field names to validation error messages.
     *
     * @param ex the validation exception
     * @return a map of field name to error message
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleValidationExceptions(
            final MethodArgumentNotValidException ex) {
        var errors = new HashMap<String, String>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return errors;
    }

}
