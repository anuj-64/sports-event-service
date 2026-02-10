package com.example.sportsevent.exception;

import java.time.Instant;
import java.util.List;

/**
 * Standard error response body for all API errors.
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        List<FieldError> fieldErrors) {
    /**
     * Represents a field-level validation error.
     */
    public record FieldError(
            String field,
            String message,
            Object rejectedValue) {
    }

    /**
     * Factory method for simple errors without field errors.
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path, null);
    }

    /**
     * Factory method for validation errors with field errors.
     */
    public static ErrorResponse ofValidation(int status, String error, String message, String path,
            List<FieldError> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, error, message, path, fieldErrors);
    }
}
