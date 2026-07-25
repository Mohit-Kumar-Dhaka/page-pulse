package com.pagepulse.controller;

import com.pagepulse.dto.AuditRequest;
import com.pagepulse.dto.AuditResponse;
import com.pagepulse.dto.RecentSearchResponse;
import com.pagepulse.service.AuditService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for website audit operations.
 * Exposes endpoints for auditing websites and retrieving recent searches.
 */
@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AuditController {

    private final AuditService auditService;

    /**
     * Constructor injection for AuditService.
     */
    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    /**
     * Audits a website at the provided URL.
     *
     * @param request The audit request containing the URL
     * @return ResponseEntity with AuditResponse
     */
    @PostMapping("/audit")
    public ResponseEntity<AuditResponse> auditWebsite(@Valid @RequestBody AuditRequest request) {
        log.info("Received audit request for URL: {}", request.getUrl());
        AuditResponse response = auditService.auditWebsite(request.getUrl());
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves recent audit searches.
     *
     * @return ResponseEntity with list of recent searches
     */
    @GetMapping("/recent")
    public ResponseEntity<List<RecentSearchResponse>> getRecentSearches() {
        log.info("Received request for recent searches");
        List<RecentSearchResponse> recentSearches = auditService.getRecentSearches();
        return ResponseEntity.ok(recentSearches);
    }

    /**
     * Health check endpoint.
     *
     * @return ResponseEntity with health status
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "page-pulse",
                "timestamp", java.time.Instant.now().toString()
        ));
    }
}
