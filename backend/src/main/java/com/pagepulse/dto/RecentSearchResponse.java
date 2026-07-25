package com.pagepulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for recent search results.
 * Contains summary information for display in the UI.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentSearchResponse {

    /**
     * Unique identifier of the audit result.
     */
    private String id;

    /**
     * The audited URL.
     */
    private String url;

    /**
     * HTTP status code from the audit.
     */
    private int status;

    /**
     * Response time in milliseconds.
     */
    private long responseTime;

    /**
     * Page title (may be null).
     */
    private String title;

    /**
     * Timestamp when the audit was performed.
     */
    private String createdAt;
}
