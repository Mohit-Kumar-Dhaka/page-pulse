import { NextRequest, NextResponse } from "next/server";
import type { ErrorResponse } from "@/lib/types";

const BACKEND_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function POST(request: NextRequest): Promise<NextResponse> {
  try {
    let body: Record<string, unknown>;
    try {
      body = (await request.json()) as Record<string, unknown>;
    } catch {
      return buildErrorResponse("Bad Request", "Request body must be valid JSON", 400);
    }

    const { url } = body;
    if (!url || typeof url !== "string") {
      return buildErrorResponse("Invalid URL", "A valid URL string is required", 400);
    }

    // Forward the audit request to your Spring Boot backend (MongoDB)
    const backendRes = await fetch(`${BACKEND_URL}/api/audit`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ url: url.trim() }),
    });

    const data = await backendRes.json();

    if (!backendRes.ok) {
      return NextResponse.json(data, { status: backendRes.status });
    }

    return NextResponse.json(data, { status: 200 });
  } catch (error: unknown) {
    console.error("Failed to connect to Spring Boot backend:", error);
    return buildErrorResponse(
      "Internal Server Error",
      `Could not connect to the backend server. Please ensure Spring Boot is running on ${BACKEND_URL}.`,
      500
    );
  }
}

function buildErrorResponse(
  error: string,
  message: string,
  status: number
): NextResponse<ErrorResponse> {
  const body: ErrorResponse = {
    timestamp: new Date().toISOString(),
    status,
    error,
    message,
  };
  return NextResponse.json(body, { status });
}