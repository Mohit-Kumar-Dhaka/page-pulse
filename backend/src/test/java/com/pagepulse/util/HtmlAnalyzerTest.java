package com.pagepulse.util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for HtmlAnalyzer.
 */
class HtmlAnalyzerTest {

    private HtmlAnalyzer htmlAnalyzer;

    @BeforeEach
    void setUp() {
        htmlAnalyzer = new HtmlAnalyzer();
    }

    @Nested
    @DisplayName("Title Extraction Tests")
    class TitleExtractionTests {

        @Test
        @DisplayName("Should extract title from HTML")
        void shouldExtractTitle() {
            Document doc = Jsoup.parse("<html><head><title>Test Title</title></head><body></body></html>");
            String title = htmlAnalyzer.extractTitle(doc);
            assertEquals("Test Title", title);
        }

        @Test
        @DisplayName("Should return null when title is missing")
        void shouldReturnNullWhenTitleMissing() {
            Document doc = Jsoup.parse("<html><head></head><body></body></html>");
            String title = htmlAnalyzer.extractTitle(doc);
            assertNull(title);
        }

        @Test
        @DisplayName("Should return null when title is empty")
        void shouldReturnNullWhenTitleEmpty() {
            Document doc = Jsoup.parse("<html><head><title></title></head><body></body></html>");
            String title = htmlAnalyzer.extractTitle(doc);
            assertNull(title);
        }

        @Test
        @DisplayName("Should trim whitespace from title")
        void shouldTrimWhitespaceFromTitle() {
            Document doc = Jsoup.parse("<html><head><title>  Trimmed Title  </title></head><body></body></html>");
            String title = htmlAnalyzer.extractTitle(doc);
            assertEquals("Trimmed Title", title);
        }
    }

    @Nested
    @DisplayName("Meta Description Extraction Tests")
    class MetaDescriptionTests {

        @Test
        @DisplayName("Should extract meta description")
        void shouldExtractMetaDescription() {
            Document doc = Jsoup.parse(
                    "<html><head><meta name=\"description\" content=\"Test description\"></head><body></body></html>"
            );
            String desc = htmlAnalyzer.extractMetaDescription(doc);
            assertEquals("Test description", desc);
        }

        @Test
        @DisplayName("Should extract OG description as fallback")
        void shouldExtractOgDescriptionAsFallback() {
            Document doc = Jsoup.parse(
                    "<html><head><meta property=\"og:description\" content=\"OG description\"></head><body></body></html>"
            );
            String desc = htmlAnalyzer.extractMetaDescription(doc);
            assertEquals("OG description", desc);
        }

        @Test
        @DisplayName("Should prefer meta description over OG description")
        void shouldPreferMetaDescriptionOverOg() {
            Document doc = Jsoup.parse(
                    "<html><head>" +
                            "<meta name=\"description\" content=\"Meta description\">" +
                            "<meta property=\"og:description\" content=\"OG description\">" +
                            "</head><body></body></html>"
            );
            String desc = htmlAnalyzer.extractMetaDescription(doc);
            assertEquals("Meta description", desc);
        }

        @Test
        @DisplayName("Should return null when meta description is missing")
        void shouldReturnNullWhenMetaDescriptionMissing() {
            Document doc = Jsoup.parse("<html><head></head><body></body></html>");
            String desc = htmlAnalyzer.extractMetaDescription(doc);
            assertNull(desc);
        }
    }

    @Nested
    @DisplayName("H1 Count Tests")
    class H1CountTests {

        @Test
        @DisplayName("Should count single H1 tag")
        void shouldCountSingleH1() {
            Document doc = Jsoup.parse("<html><body><h1>Heading</h1></body></html>");
            int count = htmlAnalyzer.countH1Tags(doc);
            assertEquals(1, count);
        }

        @Test
        @DisplayName("Should count multiple H1 tags")
        void shouldCountMultipleH1() {
            Document doc = Jsoup.parse("<html><body><h1>First</h1><h1>Second</h1><h1>Third</h1></body></html>");
            int count = htmlAnalyzer.countH1Tags(doc);
            assertEquals(3, count);
        }

        @Test
        @DisplayName("Should return zero when no H1 tags")
        void shouldReturnZeroWhenNoH1() {
            Document doc = Jsoup.parse("<html><body><h2>Not H1</h2></body></html>");
            int count = htmlAnalyzer.countH1Tags(doc);
            assertEquals(0, count);
        }
    }

    @Nested
    @DisplayName("Missing ALT Images Tests")
    class MissingAltImagesTests {

        @Test
        @DisplayName("Should count images without ALT attribute")
        void shouldCountImagesWithoutAlt() {
            Document doc = Jsoup.parse("<html><body><img src=\"test.jpg\"></body></html>");
            int count = htmlAnalyzer.countMissingAltImages(doc);
            assertEquals(1, count);
        }

        @Test
        @DisplayName("Should not count images with ALT attribute")
        void shouldNotCountImagesWithAlt() {
            Document doc = Jsoup.parse("<html><body><img src=\"test.jpg\" alt=\"Test image\"></body></html>");
            int count = htmlAnalyzer.countMissingAltImages(doc);
            assertEquals(0, count);
        }

        @Test
        @DisplayName("Should count images with empty ALT attribute")
        void shouldCountImagesWithEmptyAlt() {
            Document doc = Jsoup.parse("<html><body><img src=\"test.jpg\" alt=\"\"></body></html>");
            int count = htmlAnalyzer.countMissingAltImages(doc);
            assertEquals(1, count);
        }

        @Test
        @DisplayName("Should count mixed images correctly")
        void shouldCountMixedImagesCorrectly() {
            Document doc = Jsoup.parse(
                    "<html><body>" +
                            "<img src=\"1.jpg\">" +
                            "<img src=\"2.jpg\" alt=\"Has alt\">" +
                            "<img src=\"3.jpg\" alt=\"\">" +
                            "<img src=\"4.jpg\">" +
                            "</body></html>"
            );
            int count = htmlAnalyzer.countMissingAltImages(doc);
            assertEquals(3, count);
        }

        @Test
        @DisplayName("Should return zero when no images")
        void shouldReturnZeroWhenNoImages() {
            Document doc = Jsoup.parse("<html><body><p>No images here</p></body></html>");
            int count = htmlAnalyzer.countMissingAltImages(doc);
            assertEquals(0, count);
        }
    }

    @Nested
    @DisplayName("Word Count Tests")
    class WordCountTests {

        @Test
        @DisplayName("Should count words in body text")
        void shouldCountWordsInBody() {
            Document doc = Jsoup.parse("<html><body><p>This is a test sentence with seven words</p></body></html>");
            int count = htmlAnalyzer.calculateWordCount(doc);
            assertEquals(8, count);
        }

        @Test
        @DisplayName("Should exclude script content from word count")
        void shouldExcludeScriptContent() {
            Document doc = Jsoup.parse(
                    "<html><body><p>Visible text</p><script>var notVisible = true;</script></body></html>"
            );
            int count = htmlAnalyzer.calculateWordCount(doc);
            assertEquals(2, count);
        }

        @Test
        @DisplayName("Should exclude style content from word count")
        void shouldExcludeStyleContent() {
            Document doc = Jsoup.parse(
                    "<html><body><p>Visible text</p><style>.hidden { display: none; }</style></body></html>"
            );
            int count = htmlAnalyzer.calculateWordCount(doc);
            assertEquals(2, count);
        }

        @Test
        @DisplayName("Should return zero for empty body")
        void shouldReturnZeroForEmptyBody() {
            Document doc = Jsoup.parse("<html><body></body></html>");
            int count = htmlAnalyzer.calculateWordCount(doc);
            assertEquals(0, count);
        }

        @Test
        @DisplayName("Should handle multiple whitespace")
        void shouldHandleMultipleWhitespace() {
            Document doc = Jsoup.parse("<html><body><p>Word1    Word2\n\nWord3\t\tWord4</p></body></html>");
            int count = htmlAnalyzer.calculateWordCount(doc);
            assertEquals(4, count);
        }
    }
}
