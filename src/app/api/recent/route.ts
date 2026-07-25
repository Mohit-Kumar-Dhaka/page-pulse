import { NextResponse } from "next/server";

const BACKEND_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

export async function GET(): Promise<NextResponse> {
  try {
    const backendRes = await fetch(`${BACKEND_URL}/api/recent`, {
      method: "GET",
      headers: { "Content-Type": "application/json" },
    });

    if (!backendRes.ok) {
      return NextResponse.json([], { status: 200 });
    }

    const data = await backendRes.json();
    return NextResponse.json(data, { status: 200 });
  } catch (error) {
    console.error("Failed to fetch recent searches from Spring Boot backend:", error);
    // Fallback to empty array so the UI doesn't crash if Spring Boot is down
    return NextResponse.json([], { status: 200 });
  }
}