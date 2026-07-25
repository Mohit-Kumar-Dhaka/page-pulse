package com.pagepulse.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Custom exception for audit-related errors.
 * Carries HTTP status code and error type for proper error response generation.
 */
@Getter
public class AuditException extends RuntimeException {

    private final HttpStatus httpStatus;
    private final String errorType;

    public AuditException(String errorType, String message, HttpStatus httpStatus) {
        super(message);
        this.errorType = errorType;
        this.httpStatus = httpStatus;
    }

    public AuditException(String errorType, String message, HttpStatus httpStatus, Throwable cause) {
        super(message, cause);
        this.errorType = errorType;
        this.httpStatus = httpStatus;
    }
}
