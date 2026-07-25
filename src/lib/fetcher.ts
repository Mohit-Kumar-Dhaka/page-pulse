export interface FetchResult {
  html: string;
  httpStatus: number;
  responseTimeMs: number;
}

const USER_AGENT = "PagePulse/1.0 (Website Auditor)";
const TIMEOUT_MS = 15_000;

export async function fetchWebsite(url: string): Promise<FetchResult> {
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), TIMEOUT_MS);

  const startTime = Date.now();

  try {
    const response = await fetch(url, {
      method: "GET",
      headers: {
        "User-Agent": USER_AGENT,
        Accept: "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
      },
      redirect: "follow",
      signal: controller.signal,
    });

    const responseTimeMs = Date.now() - startTime;
    const contentType = response.headers.get("content-type") || "";

    if (
      !contentType.includes("text/html") &&
      !contentType.includes("application/xhtml+xml") &&
      !contentType.includes("text/plain")
    ) {
      throw new AuditError(
        "Unsupported Content Type",
        `The URL returned "${contentType}" which is not HTML`,
        415
      );
    }

    const html = await response.text();

    return {
      html,
      httpStatus: response.status,
      responseTimeMs,
    };
  } catch (error: unknown) {
    if (error instanceof AuditError) {
      throw error;
    }

    if (error instanceof DOMException && error.name === "AbortError") {
      throw new AuditError(
        "Connection Timeout",
        `Request timed out after ${TIMEOUT_MS / 1000} seconds`,
        408
      );
    }

    const errMsg = error instanceof Error ? error.message : String(error);

    if (errMsg.includes("ENOTFOUND") || errMsg.includes("getaddrinfo")) {
      throw new AuditError(
        "Unknown Host",
        "The host could not be resolved. Please check the URL.",
        502
      );
    }

    if (errMsg.includes("ECONNREFUSED")) {
      throw new AuditError(
        "Host Unreachable",
        "Connection was refused by the server.",
        502
      );
    }

    if (errMsg.includes("certificate") || errMsg.includes("SSL")) {
      throw new AuditError(
        "SSL Error",
        "SSL/TLS certificate issue with the URL.",
        495
      );
    }

    throw new AuditError(
      "Connection Error",
      `Failed to fetch: ${errMsg}`,
      500
    );
  } finally {
    clearTimeout(timeoutId);
  }
}

export class AuditError extends Error {
  public readonly errorType: string;
  public readonly statusCode: number;

  constructor(errorType: string, message: string, statusCode: number) {
    super(message);
    this.errorType = errorType;
    this.statusCode = statusCode;
    this.name = "AuditError";
  }
}
