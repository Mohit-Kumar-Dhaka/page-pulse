package com.pagepulse.validation;

import com.pagepulse.exception.InvalidUrlException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for UrlValidator.
 */
class UrlValidatorTest {

    private UrlValidator urlValidator;

    @BeforeEach
    void setUp() {
        urlValidator = new UrlValidator();
    }

    @Nested
    @DisplayName("Valid URL Tests")
    class ValidUrlTests {

        @Test
        @DisplayName("Should accept valid HTTP URL")
        void shouldAcceptValidHttpUrl() {
            String result = urlValidator.validate("http://example.com");
            assertEquals("http://example.com", result);
        }

        @Test
        @DisplayName("Should accept valid HTTPS URL")
        void shouldAcceptValidHttpsUrl() {
            String result = urlValidator.validate("https://example.com");
            assertEquals("https://example.com", result);
        }

        @Test
        @DisplayName("Should accept URL with path")
        void shouldAcceptUrlWithPath() {
            String result = urlValidator.validate("https://example.com/path/to/page");
            assertEquals("https://example.com/path/to/page", result);
        }

        @Test
        @DisplayName("Should accept URL with query parameters")
        void shouldAcceptUrlWithQueryParams() {
            String result = urlValidator.validate("https://example.com?foo=bar&baz=qux");
            assertEquals("https://example.com?foo=bar&baz=qux", result);
        }

        @Test
        @DisplayName("Should trim whitespace from URL")
        void shouldTrimWhitespace() {
            String result = urlValidator.validate("  https://example.com  ");
            assertEquals("https://example.com", result);
        }

        @Test
        @DisplayName("Should accept localhost URL")
        void shouldAcceptLocalhostUrl() {
            String result = urlValidator.validate("http://localhost:8080");
            assertEquals("http://localhost:8080", result);
        }
    }

    @Nested
    @DisplayName("Invalid URL Tests")
    class InvalidUrlTests {

        @Test
        @DisplayName("Should reject null URL")
        void shouldRejectNullUrl() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate(null)
            );
            assertEquals("URL is required", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject empty URL")
        void shouldRejectEmptyUrl() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate("")
            );
            assertEquals("URL cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject whitespace-only URL")
        void shouldRejectWhitespaceOnlyUrl() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate("   ")
            );
            assertEquals("URL cannot be empty", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject FTP protocol")
        void shouldRejectFtpProtocol() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate("ftp://example.com")
            );
            assertEquals("Only HTTP and HTTPS protocols are supported", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject URL without protocol")
        void shouldRejectUrlWithoutProtocol() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate("example.com")
            );
            assertEquals("Only HTTP and HTTPS protocols are supported", exception.getMessage());
        }

        @Test
        @DisplayName("Should reject malformed URL")
        void shouldRejectMalformedUrl() {
            InvalidUrlException exception = assertThrows(
                    InvalidUrlException.class,
                    () -> urlValidator.validate("http://")
            );
            assertNotNull(exception.getMessage());
        }
    }
}
