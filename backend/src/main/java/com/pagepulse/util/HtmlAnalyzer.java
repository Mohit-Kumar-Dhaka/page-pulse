package com.pagepulse.util;

import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Utility class for analyzing HTML documents.
 * Extracts SEO and accessibility metrics from parsed HTML.
 */
@Slf4j
@Component
public class HtmlAnalyzer {

    /**
     * Extracts the page title from the document.
     *
     * @param document The Jsoup document
     * @return The page title, or null if not found
     */
    public String extractTitle(Document document) {
        String title = document.title();
        if (title != null && !title.trim().isEmpty()) {
            log.debug("Extracted title: {}", title);
            return title.trim();
        }
        return null;
    }

    /**
     * Extracts the meta description from the document.
     * Checks both standard meta description and Open Graph description.
     *
     * @param document The Jsoup document
     * @return The meta description, or null if not found
     */
    public String extractMetaDescription(Document document) {
        // Try standard meta description
        Element metaDesc = document.selectFirst("meta[name=description]");
        if (metaDesc != null) {
            String content = metaDesc.attr("content");
            if (content != null && !content.trim().isEmpty()) {
                log.debug("Extracted meta description: {}", content);
                return content.trim();
            }
        }

        // Try Open Graph description as fallback
        Element ogDesc = document.selectFirst("meta[property=og:description]");
        if (ogDesc != null) {
            String content = ogDesc.attr("content");
            if (content != null && !content.trim().isEmpty()) {
                log.debug("Extracted OG description: {}", content);
                return content.trim();
            }
        }

        return null;
    }

    /**
     * Counts the number of H1 tags in the document.
     *
     * @param document The Jsoup document
     * @return The count of H1 tags
     */
    public int countH1Tags(Document document) {
        Elements h1Tags = document.select("h1");
        int count = h1Tags.size();
        log.debug("H1 tag count: {}", count);
        return count;
    }

    /**
     * Counts images that are missing the ALT attribute.
     *
     * @param document The Jsoup document
     * @return The count of images without ALT attribute
     */
    public int countMissingAltImages(Document document) {
        Elements images = document.select("img");
        int missingAlt = 0;

        for (Element img : images) {
            String alt = img.attr("alt");
            if (alt == null || alt.trim().isEmpty()) {
                missingAlt++;
            }
        }

        log.debug("Images missing ALT: {} out of {}", missingAlt, images.size());
        return missingAlt;
    }

    /**
     * Calculates the approximate word count of visible body text.
     * Excludes script, style, noscript, svg, and hidden elements.
     *
     * @param document The Jsoup document
     * @return The approximate word count
     */
    public int calculateWordCount(Document document) {
        // Remove non-visible elements
        document.select("script, style, noscript, svg, [hidden], [aria-hidden=true]").remove();

        // Get body text
        Element body = document.body();
        if (body == null) {
            return 0;
        }

        String text = body.text();
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }

        // Split by whitespace and count non-empty words
        String[] words = text.trim().split("\\s+");
        int count = (int) Arrays.stream(words)
                .filter(word -> !word.isEmpty())
                .count();

        log.debug("Word count: {}", count);
        return count;
    }
}
