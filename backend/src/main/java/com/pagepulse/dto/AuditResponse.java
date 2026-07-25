package com.pagepulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO containing the audit results.
 * Includes all metrics extracted from the analyzed webpage.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditResponse {

    /**
     * HTTP status code returned by the website.
     */
    private int status;

    /**
     * Total response time in milliseconds.
     */
    private long responseTime;

    /**
     * Page title extracted from the title tag.
     */
    private String title;

    /**
     * Meta description extracted from meta tags.
     */
    private String metaDescription;

    /**
     * Number of H1 tags found on the page.
     */
    private int h1Count;

    /**
     * Number of images missing the ALT attribute.
     */
    private int missingAltImages;

    /**
     * Approximate word count of visible body text.
     */
    private int wordCount;
}
