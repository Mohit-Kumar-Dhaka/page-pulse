package com.pagepulse.service;

import com.pagepulse.dto.AuditResponse;
import com.pagepulse.dto.RecentSearchResponse;

import java.util.List;

/**
 * Service interface for website auditing operations.
 */
public interface AuditService {

    /**
     * Audits a website at the given URL.
     *
     * @param url The URL to audit
     * @return AuditResponse containing the audit results
     */
    AuditResponse auditWebsite(String url);

    /**
     * Retrieves recent audit searches.
     *
     * @return List of recent audit results
     */
    List<RecentSearchResponse> getRecentSearches();
}
