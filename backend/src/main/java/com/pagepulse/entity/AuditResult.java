package com.pagepulse.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * MongoDB document entity for storing audit results.
 * Automatically tracks creation timestamp.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "audit_results")
public class AuditResult {

    @Id
    private String id;

    @Indexed
    private String url;

    private int status;

    private long responseTime;

    private String title;

    private String metaDescription;

    private int h1Count;

    private int missingAltImages;

    private int wordCount;

    @CreatedDate
    @Indexed
    private Instant createdAt;

    private String errorMessage;
}
