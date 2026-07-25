import * as cheerio from "cheerio";
import type { AuditResponse } from "./types";

/**
 * Analyzes HTML content and extracts audit metrics.
 */
export function analyzeHtml(
  html: string,
  httpStatus: number,
  responseTimeMs: number
): AuditResponse {
  const $ = cheerio.load(html);

  // Extract page title
  const title = $("title").first().text().trim() || null;

  // Extract meta description
  const metaDescription =
    $('meta[name="description"]').attr("content")?.trim() ||
    $('meta[property="og:description"]').attr("content")?.trim() ||
    null;

  // Count H1 tags
  const h1Count = $("h1").length;

  // Count images missing ALT attribute
  const allImages = $("img");
  let missingAltImages = 0;
  allImages.each((_, el) => {
    const alt = $(el).attr("alt");
    if (alt === undefined || alt.trim() === "") {
      missingAltImages++;
    }
  });

  // Word count: visible body text only
  $("script, style, noscript, svg, [hidden], [aria-hidden='true']").remove();

  const bodyText = $("body").text();
  const words = bodyText
    .replace(/\s+/g, " ")
    .trim()
    .split(/\s+/)
    .filter((word) => word.length > 0);
  const wordCount = words.length;

  return {
    status: httpStatus,
    responseTime: responseTimeMs,
    title,
    metaDescription,
    h1Count,
    missingAltImages,
    wordCount,
  };
}
