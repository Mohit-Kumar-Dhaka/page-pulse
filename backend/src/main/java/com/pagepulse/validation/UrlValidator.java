package com.pagepulse.validation;

import com.pagepulse.exception.InvalidUrlException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Set;

/**
 * Validates URLs for the audit service.
 * Ensures URLs are well-formed and use supported protocols.
 */
@Slf4j
@Component
public class UrlValidator {

    private static final Set<String> SUPPORTED_PROTOCOLS = Set.of("http", "https");

    /**
     * Validates the given URL string.
     *
     * @param url The URL to validate
     * @return The validated and trimmed URL
     * @throws InvalidUrlException if the URL is invalid
     */
    public String validate(String url) {
        // Check for null
        if (url == null) {
            throw new InvalidUrlException("URL is required");
        }

        // Trim and check for empty
        String trimmed = url.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidUrlException("URL cannot be empty");
        }

        // Check protocol prefix
        if (!trimmed.toLowerCase().startsWith("http://") && !trimmed.toLowerCase().startsWith("https://")) {
            throw new InvalidUrlException("Only HTTP and HTTPS protocols are supported");
        }

        // Parse and validate URL structure
        try {
            URI uri = new URI(trimmed);
            URL parsedUrl = uri.toURL();

            // Validate protocol
            String protocol = parsedUrl.getProtocol().toLowerCase();
            if (!SUPPORTED_PROTOCOLS.contains(protocol)) {
                throw new InvalidUrlException("Only HTTP and HTTPS protocols are supported");
            }

            // Validate host
            String host = parsedUrl.getHost();
            if (host == null || host.isEmpty()) {
                throw new InvalidUrlException("URL must contain a valid hostname");
            }

            // Basic hostname validation (should contain at least one dot unless localhost)
            if (!host.equalsIgnoreCase("localhost") && !host.contains(".")) {
                throw new InvalidUrlException("URL must contain a valid hostname");
            }

            log.debug("URL validated successfully: {}", trimmed);
            return trimmed;

        } catch (URISyntaxException | MalformedURLException e) {
            log.warn("URL validation failed: {} - {}", trimmed, e.getMessage());
            throw new InvalidUrlException("Please provide a valid HTTP or HTTPS URL", e);
        }
    }
}
