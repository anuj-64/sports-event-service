package com.example.sportsevent.exception;

import org.springframework.http.HttpStatus;

/**
 * Enum containing all application error codes with their details.
 */
public enum ErrorCode {

    // Validation Errors (400)
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Request validation failed"),
    INVALID_EVENT_STATUS(HttpStatus.BAD_REQUEST, "INVALID_EVENT_STATUS", "Invalid event status provided"),
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Invalid request format"),

    // Not Found Errors (404)
    EVENT_NOT_FOUND(HttpStatus.NOT_FOUND, "EVENT_NOT_FOUND", "Event not found"),

    // External Service Errors (503)
    EXTERNAL_API_ERROR(HttpStatus.SERVICE_UNAVAILABLE, "EXTERNAL_API_ERROR", "External API call failed"),
    EXTERNAL_API_TIMEOUT(HttpStatus.SERVICE_UNAVAILABLE, "EXTERNAL_API_TIMEOUT", "External API request timed out"),

    // Internal Errors (500)
    MESSAGE_PUBLISH_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "MESSAGE_PUBLISH_ERROR",
            "Failed to publish message to Kafka"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "An unexpected error occurred");

    private final HttpStatus status;
    private final String code;
    private final String defaultMessage;

    ErrorCode(HttpStatus status, String code, String defaultMessage) {
        this.status = status;
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCode() {
        return code;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
