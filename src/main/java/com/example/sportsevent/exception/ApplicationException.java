package com.example.sportsevent.exception;

/**
 * Single application exception that uses ErrorCode for details.
 * This replaces multiple exception classes with one flexible exception.
 */
public class ApplicationException extends RuntimeException {

    private final ErrorCode errorCode;
    private final String detail;

    /**
     * Create exception with error code and default message.
     */
    public ApplicationException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.detail = null;
    }

    /**
     * Create exception with error code and custom detail message.
     */
    public ApplicationException(ErrorCode errorCode, String detail) {
        super(detail != null ? detail : errorCode.getDefaultMessage());
        this.errorCode = errorCode;
        this.detail = detail;
    }

    /**
     * Create exception with error code, custom detail, and cause.
     */
    public ApplicationException(ErrorCode errorCode, String detail, Throwable cause) {
        super(detail != null ? detail : errorCode.getDefaultMessage(), cause);
        this.errorCode = errorCode;
        this.detail = detail;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getDetail() {
        return detail;
    }
}
