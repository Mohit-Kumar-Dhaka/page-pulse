package com.pagepulse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pagepulse.dto.AuditRequest;
import com.pagepulse.dto.AuditResponse;
import com.pagepulse.dto.RecentSearchResponse;
import com.pagepulse.exception.AuditException;
import com.pagepulse.exception.GlobalExceptionHandler;
import com.pagepulse.exception.InvalidUrlException;
import com.pagepulse.service.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for AuditController.
 */
@ExtendWith(MockitoExtension.class)
class AuditControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuditService auditService;

    @InjectMocks
    private AuditController auditController;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(auditController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("POST /api/audit Tests")
    class AuditEndpointTests {

        @Test
        @DisplayName("Should return audit response for valid URL")
        void shouldReturnAuditResponseForValidUrl() throws Exception {
            AuditResponse response = AuditResponse.builder()
                    .status(200)
                    .responseTime(150)
                    .title("Example Domain")
                    .metaDescription("Example description")
                    .h1Count(1)
                    .missingAltImages(2)
                    .wordCount(350)
                    .build();

            when(auditService.auditWebsite("https://example.com")).thenReturn(response);

            AuditRequest request = AuditRequest.builder().url("https://example.com").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(200))
                    .andExpect(jsonPath("$.responseTime").value(150))
                    .andExpect(jsonPath("$.title").value("Example Domain"))
                    .andExpect(jsonPath("$.metaDescription").value("Example description"))
                    .andExpect(jsonPath("$.h1Count").value(1))
                    .andExpect(jsonPath("$.missingAltImages").value(2))
                    .andExpect(jsonPath("$.wordCount").value(350));
        }

        @Test
        @DisplayName("Should return 400 for invalid URL")
        void shouldReturn400ForInvalidUrl() throws Exception {
            when(auditService.auditWebsite("invalid")).thenThrow(
                    new InvalidUrlException("Please provide a valid HTTP or HTTPS URL")
            );

            AuditRequest request = AuditRequest.builder().url("invalid").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("Invalid URL"))
                    .andExpect(jsonPath("$.message").value("Please provide a valid HTTP or HTTPS URL"));
        }

        @Test
        @DisplayName("Should return 400 for empty URL")
        void shouldReturn400ForEmptyUrl() throws Exception {
            AuditRequest request = AuditRequest.builder().url("").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should return 408 for timeout")
        void shouldReturn408ForTimeout() throws Exception {
            when(auditService.auditWebsite(anyString())).thenThrow(
                    new AuditException("Connection Timeout", "The request timed out", HttpStatus.REQUEST_TIMEOUT)
            );

            AuditRequest request = AuditRequest.builder().url("https://slow-site.com").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isRequestTimeout())
                    .andExpect(jsonPath("$.error").value("Connection Timeout"));
        }

        @Test
        @DisplayName("Should return 415 for non-HTML response")
        void shouldReturn415ForNonHtmlResponse() throws Exception {
            when(auditService.auditWebsite(anyString())).thenThrow(
                    new AuditException("Unsupported Content Type", "The URL returned PDF content", HttpStatus.UNSUPPORTED_MEDIA_TYPE)
            );

            AuditRequest request = AuditRequest.builder().url("https://example.com/file.pdf").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isUnsupportedMediaType())
                    .andExpect(jsonPath("$.error").value("Unsupported Content Type"));
        }

        @Test
        @DisplayName("Should return 502 for unknown host")
        void shouldReturn502ForUnknownHost() throws Exception {
            when(auditService.auditWebsite(anyString())).thenThrow(
                    new AuditException("Unknown Host", "The host could not be resolved", HttpStatus.BAD_GATEWAY)
            );

            AuditRequest request = AuditRequest.builder().url("https://nonexistent-host.invalid").build();

            mockMvc.perform(post("/api/audit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadGateway())
                    .andExpect(jsonPath("$.error").value("Unknown Host"));
        }
    }

    @Nested
    @DisplayName("GET /api/recent Tests")
    class RecentEndpointTests {

        @Test
        @DisplayName("Should return recent searches")
        void shouldReturnRecentSearches() throws Exception {
            List<RecentSearchResponse> recentSearches = List.of(
                    RecentSearchResponse.builder()
                            .id("1")
                            .url("https://example1.com")
                            .status(200)
                            .responseTime(100)
                            .title("Example 1")
                            .createdAt("2024-01-15T10:00:00Z")
                            .build(),
                    RecentSearchResponse.builder()
                            .id("2")
                            .url("https://example2.com")
                            .status(200)
                            .responseTime(150)
                            .title("Example 2")
                            .createdAt("2024-01-15T09:00:00Z")
                            .build()
            );

            when(auditService.getRecentSearches()).thenReturn(recentSearches);

            mockMvc.perform(get("/api/recent"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].url").value("https://example1.com"))
                    .andExpect(jsonPath("$[1].url").value("https://example2.com"));
        }

        @Test
        @DisplayName("Should return empty list when no recent searches")
        void shouldReturnEmptyListWhenNoRecentSearches() throws Exception {
            when(auditService.getRecentSearches()).thenReturn(List.of());

            mockMvc.perform(get("/api/recent"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }
    }

    @Nested
    @DisplayName("GET /api/health Tests")
    class HealthEndpointTests {

        @Test
        @DisplayName("Should return health status")
        void shouldReturnHealthStatus() throws Exception {
            mockMvc.perform(get("/api/health"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("UP"))
                    .andExpect(jsonPath("$.service").value("page-pulse"));
        }
    }
}
