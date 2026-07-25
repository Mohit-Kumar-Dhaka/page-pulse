package com.pagepulse.exception;

import com.pagepulse.dto.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import javax.net.ssl.SSLException;

/**
 * Global exception handler for REST controllers.
 * Converts exceptions to standardized ErrorResponse DTOs.
 * Never exposes stack traces to clients.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle custom AuditException.
     */
    @ExceptionHandler(AuditException.class)
    public ResponseEntity<ErrorResponse> handleAuditException(AuditException ex) {
        log.warn("Audit exception: {} - {}", ex.getErrorType(), ex.getMessage());
        return buildErrorResponse(ex.getHttpStatus(), ex.getErrorType(), ex.getMessage());
    }

    /**
     * Handle InvalidUrlException.
     */
    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ErrorResponse> handleInvalidUrlException(InvalidUrlException ex) {
        log.warn("Invalid URL: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid URL", ex.getMessage());
    }

    /**
     * Handle validation errors from @Valid annotations.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex) {
        StringBuilder message = new StringBuilder();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            if (message.length() > 0) {
                message.append("; ");
            }
            message.append(error.getDefaultMessage());
        }
        log.warn("Validation error: {}", message);
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Validation Error", message.toString());
    }

    /**
     * Handle malformed JSON request body.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Malformed request body: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Request body must be valid JSON");
    }

    /**
     * Handle type mismatch errors.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Type mismatch: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", "Invalid parameter type");
    }

    /**
     * Handle connection timeout.
     */
    @ExceptionHandler(SocketTimeoutException.class)
    public ResponseEntity<ErrorResponse> handleSocketTimeout(SocketTimeoutException ex) {
        log.warn("Socket timeout: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.REQUEST_TIMEOUT, "Connection Timeout",
                "The request timed out. The website may be slow or unreachable.");
    }

    /**
     * Handle unknown host (DNS resolution failure).
     */
    @ExceptionHandler(UnknownHostException.class)
    public ResponseEntity<ErrorResponse> handleUnknownHost(UnknownHostException ex) {
        log.warn("Unknown host: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_GATEWAY, "Unknown Host",
                "The host could not be resolved. Please check the URL and try again.");
    }

    /**
     * Handle connection refused.
     */
    @ExceptionHandler(ConnectException.class)
    public ResponseEntity<ErrorResponse> handleConnectException(ConnectException ex) {
        log.warn("Connection exception: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_GATEWAY, "Host Unreachable",
                "Connection was refused by the server at the provided URL.");
    }

    /**
     * Handle SSL/TLS errors.
     */
    @ExceptionHandler(SSLException.class)
    public ResponseEntity<ErrorResponse> handleSSLException(SSLException ex) {
        log.warn("SSL exception: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.valueOf(495), "SSL Error",
                "There was an SSL/TLS certificate issue with the provided URL.");
    }

    /**
     * Handle all other unexpected exceptions.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error",
                "An unexpected error occurred while processing the request");
    }

    /**
     * Build a standardized error response.
     */
    private ResponseEntity<ErrorResponse> buildErrorResponse(HttpStatus status, String error, String message) {
        ErrorResponse response = ErrorResponse.of(status.value(), error, message);
        return ResponseEntity.status(status).body(response);
    }
}
