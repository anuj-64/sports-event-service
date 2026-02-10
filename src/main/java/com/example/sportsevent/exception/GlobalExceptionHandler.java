package com.example.sportsevent.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/**
 * Global exception handler for the application.
 * Maps exceptions to standardized error responses.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

        /**
         * Handles ApplicationException with ErrorCode.
         */
        @ExceptionHandler(ApplicationException.class)
        public ResponseEntity<ErrorResponse> handleApplicationException(
                        ApplicationException ex, HttpServletRequest request) {

                ErrorCode errorCode = ex.getErrorCode();
                log.error(String.format("Application error: %s - %s", errorCode.getCode(), ex.getMessage()));

                ErrorResponse response = ErrorResponse.of(
                                errorCode.getStatus().value(),
                                errorCode.getCode(),
                                ex.getMessage(),
                                request.getRequestURI());

                return ResponseEntity.status(errorCode.getStatus()).body(response);
        }

        /**
         * Handles validation errors from @Valid annotations.
         */
        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ErrorResponse> handleValidationException(
                        MethodArgumentNotValidException ex, HttpServletRequest request) {

                log.warn(String.format("Validation error on %s: %s", request.getRequestURI(), ex.getMessage()));

                List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(error -> new ErrorResponse.FieldError(
                                                error.getField(),
                                                error.getDefaultMessage(),
                                                error.getRejectedValue()))
                                .toList();

                ErrorCode errorCode = ErrorCode.VALIDATION_ERROR;
                ErrorResponse response = ErrorResponse.ofValidation(
                                errorCode.getStatus().value(),
                                errorCode.getCode(),
                                errorCode.getDefaultMessage(),
                                request.getRequestURI(),
                                fieldErrors);

                return ResponseEntity.badRequest().body(response);
        }

        /**
         * Handles type mismatch errors.
         */
        @ExceptionHandler(MethodArgumentTypeMismatchException.class)
        public ResponseEntity<ErrorResponse> handleTypeMismatchException(
                        MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

                log.warn(String.format("Type mismatch on %s: %s", request.getRequestURI(), ex.getMessage()));

                String message = String.format("Invalid value '%s' for parameter '%s'",
                                ex.getValue(), ex.getName());

                ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
                ErrorResponse response = ErrorResponse.of(
                                errorCode.getStatus().value(),
                                errorCode.getCode(),
                                message,
                                request.getRequestURI());

                return ResponseEntity.badRequest().body(response);
        }

        /**
         * Handles all other unexpected exceptions.
         */
        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(
                        Exception ex, HttpServletRequest request) {

                log.error(String.format("Unexpected error on %s: %s", request.getRequestURI(), ex.getMessage()), ex);

                ErrorCode errorCode = ErrorCode.INTERNAL_ERROR;
                ErrorResponse response = ErrorResponse.of(
                                errorCode.getStatus().value(),
                                errorCode.getCode(),
                                errorCode.getDefaultMessage(),
                                request.getRequestURI());

                return ResponseEntity.internalServerError().body(response);
        }
}
