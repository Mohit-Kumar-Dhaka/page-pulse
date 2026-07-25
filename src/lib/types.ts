// Request DTO
export interface AuditRequest {
  url: string;
}

// Response DTO
export interface AuditResponse {
  status: number;
  responseTime: number;
  title: string | null;
  metaDescription: string | null;
  h1Count: number;
  missingAltImages: number;
  wordCount: number;
}

// Error DTO
export interface ErrorResponse {
  timestamp: string;
  status: number;
  error: string;
  message: string;
}

// Recent Search
export interface RecentSearch {
  id: number;
  url: string;
  status: number;
  responseTime: number;
  title: string | null;
  createdAt: string;
}
