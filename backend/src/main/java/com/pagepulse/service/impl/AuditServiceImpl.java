package com.pagepulse.service.impl;

import com.pagepulse.dto.AuditResponse;
import com.pagepulse.dto.RecentSearchResponse;
import com.pagepulse.entity.AuditResult;
import com.pagepulse.exception.AuditException;
import com.pagepulse.repository.AuditResultRepository;
import com.pagepulse.service.AuditService;
import com.pagepulse.util.HtmlAnalyzer;
import com.pagepulse.validation.UrlValidator;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.UnsupportedMimeTypeException;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLException;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of the AuditService.
 * Handles website fetching, HTML analysis, and result persistence.
 */
@Slf4j
@Service
public class AuditServiceImpl implements AuditService {

    private final UrlValidator urlValidator;
    private final HtmlAnalyzer htmlAnalyzer;
    private final AuditResultRepository auditResultRepository;

    @Value("${app.jsoup.timeout:15000}")
    private int timeout;

    @Value("${app.jsoup.user-agent:PagePulse/1.0}")
    private String userAgent;

    @Value("${app.jsoup.max-body-size:10485760}")
    private int maxBodySize;

    /**
     * Constructor injection for dependencies.
     */
    public AuditServiceImpl(UrlValidator urlValidator,
                            HtmlAnalyzer htmlAnalyzer,
                            AuditResultRepository auditResultRepository) {
        this.urlValidator = urlValidator;
        this.htmlAnalyzer = htmlAnalyzer;
        this.auditResultRepository = auditResultRepository;
    }

    @Override
    public AuditResponse auditWebsite(String url) {
        // Validate URL
        String validatedUrl = urlValidator.validate(url);
        log.info("Starting audit for URL: {}", validatedUrl);

        long startTime = System.currentTimeMillis();
        Document document;
        int httpStatus;

        try {
            // Configure and execute request
            Connection connection = Jsoup.connect(validatedUrl)
                    .userAgent(userAgent)
                    .timeout(timeout)
                    .maxBodySize(maxBodySize)
                    .followRedirects(true)
                    .ignoreHttpErrors(true)
                    .ignoreContentType(false);

            Connection.Response response = connection.execute();
            long responseTime = System.currentTimeMillis() - startTime;
            httpStatus = response.statusCode();

            // Check content type
            String contentType = response.contentType();
            if (contentType != null && 
                !contentType.contains("text/html") && 
                !contentType.contains("application/xhtml+xml") &&
                !contentType.contains("text/plain")) {
                throw new AuditException("Unsupported Content Type",
                        "The URL returned content of type \"" + contentType + "\" which is not HTML",
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE);
            }

            // Parse document
            document = response.parse();

            // Analyze HTML
            AuditResponse auditResponse = AuditResponse.builder()
                    .status(httpStatus)
                    .responseTime(responseTime)
                    .title(htmlAnalyzer.extractTitle(document))
                    .metaDescription(htmlAnalyzer.extractMetaDescription(document))
                    .h1Count(htmlAnalyzer.countH1Tags(document))
                    .missingAltImages(htmlAnalyzer.countMissingAltImages(document))
                    .wordCount(htmlAnalyzer.calculateWordCount(document))
                    .build();

            // Save to database (non-blocking, don't fail audit if save fails)
            saveAuditResult(validatedUrl, auditResponse);

            log.info("Audit completed for URL: {} in {}ms", validatedUrl, responseTime);
            return auditResponse;

        } catch (SocketTimeoutException e) {
            log.warn("Timeout while fetching URL: {}", validatedUrl);
            throw new AuditException("Connection Timeout",
                    "The request to " + validatedUrl + " timed out after " + (timeout / 1000) + " seconds",
                    HttpStatus.REQUEST_TIMEOUT, e);

        } catch (UnknownHostException e) {
            log.warn("Unknown host: {}", validatedUrl);
            throw new AuditException("Unknown Host",
                    "The host could not be resolved. Please check the URL and try again.",
                    HttpStatus.BAD_GATEWAY, e);

        } catch (SSLException e) {
            log.warn("SSL error for URL: {} - {}", validatedUrl, e.getMessage());
            throw new AuditException("SSL Error",
                    "There was an SSL/TLS certificate issue with the provided URL.",
                    HttpStatus.valueOf(495), e);

        } catch (UnsupportedMimeTypeException e) {
            log.warn("Unsupported MIME type for URL: {} - {}", validatedUrl, e.getMimeType());
            throw new AuditException("Unsupported Content Type",
                    "The URL returned content of type \"" + e.getMimeType() + "\" which is not HTML",
                    HttpStatus.UNSUPPORTED_MEDIA_TYPE, e);

        } catch (HttpStatusException e) {
            log.warn("HTTP error for URL: {} - Status: {}", validatedUrl, e.getStatusCode());
            throw new AuditException("HTTP Error",
                    "The server returned HTTP status " + e.getStatusCode(),
                    HttpStatus.valueOf(e.getStatusCode()), e);

        } catch (IOException e) {
            log.error("IO error while fetching URL: {} - {}", validatedUrl, e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("Connection refused")) {
                throw new AuditException("Host Unreachable",
                        "Connection was refused by the server at the provided URL.",
                        HttpStatus.BAD_GATEWAY, e);
            }
            throw new AuditException("Connection Error",
                    "Failed to connect to the website: " + e.getMessage(),
                    HttpStatus.BAD_GATEWAY, e);

        } catch (AuditException e) {
            throw e;

        } catch (Exception e) {
            log.error("Unexpected error while auditing URL: {}", validatedUrl, e);
            throw new AuditException("Unexpected Error",
                    "An unexpected error occurred while processing the audit",
                    HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    @Override
    public List<RecentSearchResponse> getRecentSearches() {
        try {
            List<AuditResult> results = auditResultRepository.findTop10ByOrderByCreatedAtDesc();
            return results.stream()
                    .map(this::mapToRecentSearchResponse)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Error fetching recent searches", e);
            return List.of();
        }
    }

    /**
     * Saves the audit result to the database.
     * Catches exceptions to prevent failing the audit if save fails.
     */
    private void saveAuditResult(String url, AuditResponse response) {
        try {
            AuditResult result = AuditResult.builder()
                    .url(url)
                    .status(response.getStatus())
                    .responseTime(response.getResponseTime())
                    .title(response.getTitle())
                    .metaDescription(response.getMetaDescription())
                    .h1Count(response.getH1Count())
                    .missingAltImages(response.getMissingAltImages())
                    .wordCount(response.getWordCount())
                    .build();

            auditResultRepository.save(result);
            log.debug("Audit result saved for URL: {}", url);
        } catch (Exception e) {
            log.error("Failed to save audit result for URL: {}", url, e);
        }
    }

    /**
     * Maps an AuditResult entity to a RecentSearchResponse DTO.
     */
    private RecentSearchResponse mapToRecentSearchResponse(AuditResult result) {
        return RecentSearchResponse.builder()
                .id(result.getId())
                .url(result.getUrl())
                .status(result.getStatus())
                .responseTime(result.getResponseTime())
                .title(result.getTitle())
                .createdAt(result.getCreatedAt() != null ? result.getCreatedAt().toString() : null)
                .build();
    }
}
