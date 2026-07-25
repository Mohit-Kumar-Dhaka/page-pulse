import { describe, it, expect } from "vitest";
import { analyzeHtml } from "./analyzer";

describe("analyzeHtml", () => {
  // Happy path
  it("should successfully parse a well-formed HTML page (happy path)", () => {
    const html = `
      <!DOCTYPE html>
      <html>
        <head>
          <title>Page Pulse Auditor</title>
          <meta name="description" content="A modern website auditor for performance, SEO, and accessibility.">
        </head>
        <body>
          <h1>Welcome to Page Pulse</h1>
          <p>This is a test webpage with some words.</p>
          <img src="logo.png" alt="Company Logo">
          <img src="banner.png" alt="Welcome Banner">
        </body>
      </html>
    `;

    const result = analyzeHtml(html, 200, 150);

    expect(result.status).toBe(200);
    expect(result.responseTime).toBe(150);
    expect(result.title).toBe("Page Pulse Auditor");
    expect(result.metaDescription).toBe("A modern website auditor for performance, SEO, and accessibility.");
    expect(result.h1Count).toBe(1);
    expect(result.missingAltImages).toBe(0);
    expect(result.wordCount).toBe(12); // "Welcome to Page Pulse" (4) + "This is a test webpage with some words" (8) = 12 words
  });

  // Failure / Edge Case 1: Empty or malformed HTML
  it("should handle empty or completely malformed HTML gracefully (failure/edge case 1)", () => {
    const html = "";
    const result = analyzeHtml(html, 500, 300);

    expect(result.status).toBe(500);
    expect(result.responseTime).toBe(300);
    expect(result.title).toBeNull();
    expect(result.metaDescription).toBeNull();
    expect(result.h1Count).toBe(0);
    expect(result.missingAltImages).toBe(0);
    expect(result.wordCount).toBe(0);
  });

  // Failure / Edge Case 2: Missing title, description, and images with missing ALT attributes
  it("should handle missing metadata and images missing ALT attributes (failure/edge case 2)", () => {
    const html = `
      <html>
        <body>
          <img src="avatar.jpg">
          <img src="icon.svg" alt="">
          <img src="thumbnail.png" alt="  ">
          <div>No headings here.</div>
        </body>
      </html>
    `;

    const result = analyzeHtml(html, 200, 80);

    expect(result.title).toBeNull();
    expect(result.metaDescription).toBeNull();
    expect(result.h1Count).toBe(0);
    expect(result.missingAltImages).toBe(3); // undefined, empty, and whitespace-only should all count as missing
    expect(result.wordCount).toBe(3); // "No headings here." -> 3 words
  });

  // Additional check: script and style tag exclusion
  it("should exclude script and style tag content from word count", () => {
    const html = `
      <html>
        <head>
          <style>body { background: black; }</style>
        </head>
        <body>
          <p>Visible words</p>
          <script>console.log("Ignore me");</script>
        </body>
      </html>
    `;

    const result = analyzeHtml(html, 200, 100);
    expect(result.wordCount).toBe(2); // "Visible words" -> 2 words
  });
});
