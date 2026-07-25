/**
 * Validates a URL string for the audit endpoint.
 * Accepts only http and https protocols.
 */
export function validateUrl(url: unknown): string | null {
  if (url === null || url === undefined) {
    return "URL is required";
  }

  if (typeof url !== "string") {
    return "URL must be a string";
  }

  const trimmed = url.trim();

  if (trimmed.length === 0) {
    return "URL cannot be empty";
  }

  if (!/^https?:\/\//i.test(trimmed)) {
    return "Only HTTP and HTTPS protocols are supported";
  }

  try {
    const parsed = new URL(trimmed);

    if (!["http:", "https:"].includes(parsed.protocol)) {
      return "Only HTTP and HTTPS protocols are supported";
    }

    if (!parsed.hostname || parsed.hostname.length === 0) {
      return "URL must contain a valid hostname";
    }

    return null;
  } catch {
    return "Please provide a valid HTTP or HTTPS URL";
  }
}
