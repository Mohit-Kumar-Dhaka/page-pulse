package com.pagepulse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for website audit endpoint.
 * Contains the URL to be audited.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditRequest {

    @NotNull(message = "URL is required")
    @NotBlank(message = "URL cannot be empty")
    private String url;
}
