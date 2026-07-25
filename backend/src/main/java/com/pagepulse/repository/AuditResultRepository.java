package com.pagepulse.repository;

import com.pagepulse.entity.AuditResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * MongoDB repository for AuditResult documents.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface AuditResultRepository extends MongoRepository<AuditResult, String> {

    /**
     * Find the most recent audit results, ordered by creation date descending.
     *
     * @return List of recent audit results (limited by Spring Data pagination)
     */
    List<AuditResult> findTop10ByOrderByCreatedAtDesc();

    /**
     * Find audit results by URL, ordered by creation date descending.
     *
     * @param url The URL to search for
     * @return List of audit results for the given URL
     */
    List<AuditResult> findByUrlOrderByCreatedAtDesc(String url);
}
