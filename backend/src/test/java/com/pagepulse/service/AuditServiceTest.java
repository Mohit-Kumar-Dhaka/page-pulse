package com.pagepulse.service;

import com.pagepulse.dto.AuditResponse;
import com.pagepulse.dto.RecentSearchResponse;
import com.pagepulse.entity.AuditResult;
import com.pagepulse.exception.AuditException;
import com.pagepulse.exception.InvalidUrlException;
import com.pagepulse.repository.AuditResultRepository;
import com.pagepulse.service.impl.AuditServiceImpl;
import com.pagepulse.util.HtmlAnalyzer;
import com.pagepulse.validation.UrlValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AuditService.
 * Uses Mockito to mock external dependencies.
 */
@ExtendWith(MockitoExtension.class)
class AuditServiceTest {

    @Mock
    private UrlValidator urlValidator;

    @Mock
    private HtmlAnalyzer htmlAnalyzer;

    @Mock
    private AuditResultRepository auditResultRepository;

    private AuditServiceImpl auditService;

    @BeforeEach
    void setUp() {
        auditService = new AuditServiceImpl(urlValidator, htmlAnalyzer, auditResultRepository);
        ReflectionTestUtils.setField(auditService, "timeout", 15000);
        ReflectionTestUtils.setField(auditService, "userAgent", "TestAgent");
        ReflectionTestUtils.setField(auditService, "maxBodySize", 10485760);
    }

    @Nested
    @DisplayName("URL Validation Tests")
    class UrlValidationTests {

        @Test
        @DisplayName("Should throw exception for invalid URL")
        void shouldThrowExceptionForInvalidUrl() {
            when(urlValidator.validate("invalid")).thenThrow(
                    new InvalidUrlException("Please provide a valid HTTP or HTTPS URL")
            );

            assertThrows(InvalidUrlException.class, () -> auditService.auditWebsite("invalid"));
        }

        @Test
        @DisplayName("Should throw exception for null URL")
        void shouldThrowExceptionForNullUrl() {
            when(urlValidator.validate(null)).thenThrow(
                    new InvalidUrlException("URL is required")
            );

            assertThrows(InvalidUrlException.class, () -> auditService.auditWebsite(null));
        }

        @Test
        @DisplayName("Should throw exception for empty URL")
        void shouldThrowExceptionForEmptyUrl() {
            when(urlValidator.validate("")).thenThrow(
                    new InvalidUrlException("URL cannot be empty")
            );

            assertThrows(InvalidUrlException.class, () -> auditService.auditWebsite(""));
        }
    }

    @Nested
    @DisplayName("Recent Searches Tests")
    class RecentSearchesTests {

        @Test
        @DisplayName("Should return recent searches")
        void shouldReturnRecentSearches() {
            AuditResult result1 = AuditResult.builder()
                    .id("1")
                    .url("https://example1.com")
                    .status(200)
                    .responseTime(100)
                    .title("Example 1")
                    .createdAt(Instant.now())
                    .build();

            AuditResult result2 = AuditResult.builder()
                    .id("2")
                    .url("https://example2.com")
                    .status(200)
                    .responseTime(150)
                    .title("Example 2")
                    .createdAt(Instant.now())
                    .build();

            when(auditResultRepository.findTop10ByOrderByCreatedAtDesc())
                    .thenReturn(List.of(result1, result2));

            List<RecentSearchResponse> results = auditService.getRecentSearches();

            assertEquals(2, results.size());
            assertEquals("https://example1.com", results.get(0).getUrl());
            assertEquals("https://example2.com", results.get(1).getUrl());
        }

        @Test
        @DisplayName("Should return empty list when repository throws exception")
        void shouldReturnEmptyListOnError() {
            when(auditResultRepository.findTop10ByOrderByCreatedAtDesc())
                    .thenThrow(new RuntimeException("Database error"));

            List<RecentSearchResponse> results = auditService.getRecentSearches();

            assertTrue(results.isEmpty());
        }

        @Test
        @DisplayName("Should return empty list when no results")
        void shouldReturnEmptyListWhenNoResults() {
            when(auditResultRepository.findTop10ByOrderByCreatedAtDesc())
                    .thenReturn(List.of());

            List<RecentSearchResponse> results = auditService.getRecentSearches();

            assertTrue(results.isEmpty());
        }
    }
}
