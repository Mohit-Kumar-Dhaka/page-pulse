package com.pagepulse.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown when the provided URL is invalid.
 * Extends AuditException with pre-configured HTTP 400 status.
 */
public class InvalidUrlException extends AuditException {

    public InvalidUrlException(String message) {
        super("Invalid URL", message, HttpStatus.BAD_REQUEST);
    }

    public InvalidUrlException(String message, Throwable cause) {
        super("Invalid URL", message, HttpStatus.BAD_REQUEST, cause);
    }
}
