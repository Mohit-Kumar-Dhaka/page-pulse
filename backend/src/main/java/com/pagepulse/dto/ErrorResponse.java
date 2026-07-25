package com.pagepulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Standardized error response DTO.
 * Used for all error responses to maintain consistency.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    /**
     * Timestamp when the error occurred.
     */
    private String timestamp;

    /**
     * HTTP status code.
     */
    private int status;

    /**
     * Short error description.
     */
    private String error;

    /**
     * Detailed error message.
     */
    private String message;

    /**
     * Factory method to create an ErrorResponse with current timestamp.
     */
    public static ErrorResponse of(int status, String error, String message) {
        return ErrorResponse.builder()
                .timestamp(Instant.now().toString())
                .status(status)
                .error(error)
                .message(message)
                .build();
    }
}
