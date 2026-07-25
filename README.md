# ⚡ Page Pulse — Website Auditor

A modern, production-ready full-stack web application that audits any public website URL and provides detailed analysis reports on SEO, accessibility, and content metrics.

![Page Pulse](https://img.shields.io/badge/Page%20Pulse-Website%20Auditor-6366f1?style=for-the-badge)
![Next.js](https://img.shields.io/badge/Next.js-16-black?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?style=flat-square)
![React](https://img.shields.io/badge/React-19-61DAFB?style=flat-square)
![TypeScript](https://img.shields.io/badge/TypeScript-5.9-blue?style=flat-square)

---

## 📋 Project Overview

**Page Pulse** allows users to enter any public website URL and receive a comprehensive audit report. The application features:

- **Next.js Frontend** — Beautiful, responsive React UI with dark theme
- **Spring Boot Backend** — Production-ready Java REST API (in `/backend` folder)
- **Dual Database Support** — PostgreSQL (Next.js) / MongoDB (Spring Boot)
- **Real-time Analysis** — Instant website fetching and HTML parsing

---

## ✨ Features

### Core Features
- 🔍 **Website URL Auditing** — Analyze any public HTTP/HTTPS website
- 📊 **Detailed Reports** — HTTP status, response time, title, meta description, H1 count, missing ALT images, word count
- ✅ **URL Validation** — Client & server-side validation with meaningful errors
- 🛡️ **Error Handling** — Timeouts, unreachable hosts, SSL issues, non-HTML content
- 📱 **Responsive Design** — Mobile, tablet, and desktop optimized
- 🕐 **Recent Searches** — Database-backed history of last 10 audits

### Bonus Features
- 📋 **Copy JSON Report** — One-click clipboard copy
- 📥 **Download Report** — Save audit as JSON file
- 🔄 **Reset Button** — Clear results instantly
- 🔔 **Toast Notifications** — Success, error, info feedback
- 🚫 **404 Page** — Custom not-found page
- 💀 **Skeleton Loading** — Shimmer animation loading states
- ♿ **Accessibility** — ARIA labels, keyboard navigation
- 🎯 **SEO Friendly** — Meta tags, semantic HTML

### UI/UX
- 🌌 Dark gradient theme with glow effects
- 🪟 Glassmorphism cards
- ✨ Smooth CSS animations
- 🖱️ Hover effects with transforms
- ⌨️ Keyboard Enter support
- 🔒 Button disabled during loading

---

## 🏗️ Tech Stack

### Frontend (Next.js)
| Technology | Version | Purpose |
|------------|---------|---------|
| Next.js | 16 | React Framework |
| React | 19 | UI Library |
| TypeScript | 5.9 | Type Safety |
| Tailwind CSS | 4 | Styling |
| Cheerio | Latest | HTML Parsing |
| PostgreSQL | 15 | Database |
| Drizzle ORM | Latest | Database ORM |

### Backend (Spring Boot)
| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.2 | REST API Framework |
| Java | 21 | Programming Language |
| Maven | 3.9+ | Build Tool |
| MongoDB | 6.0+ | NoSQL Database |
| Jsoup | 1.17 | HTML Parsing |
| Lombok | Latest | Boilerplate Reduction |
| JUnit 5 | Latest | Unit Testing |
| Mockito | Latest | Mocking Framework |

---

## 🏛️ Architecture

### Project Structure

```
page-pulse/
│
├── backend/                           # Spring Boot Application
│   ├── src/main/java/com/pagepulse/
│   │   ├── PagePulseApplication.java
│   │   ├── controller/
│   │   │   └── AuditController.java
│   │   ├── service/
│   │   │   ├── AuditService.java
│   │   │   └── impl/AuditServiceImpl.java
│   │   ├── dto/
│   │   │   ├── AuditRequest.java
│   │   │   ├── AuditResponse.java
│   │   │   ├── ErrorResponse.java
│   │   │   └── RecentSearchResponse.java
│   │   ├── entity/
│   │   │   └── AuditResult.java
│   │   ├── repository/
│   │   │   └── AuditResultRepository.java
│   │   ├── exception/
│   │   │   ├── AuditException.java
│   │   │   ├── InvalidUrlException.java
│   │   │   └── GlobalExceptionHandler.java
│   │   ├── config/
│   │   │   └── CorsConfig.java
│   │   ├── validation/
│   │   │   └── UrlValidator.java
│   │   └── util/
│   │       └── HtmlAnalyzer.java
│   ├── src/test/java/
│   │   └── ... (Unit Tests)
│   └── pom.xml
│
└── src/                               # Next.js Application
    ├── app/
    │   ├── api/
    │   │   ├── audit/route.ts
    │   │   ├── recent/route.ts
    │   │   └── health/route.ts
    │   ├── page.tsx
    │   ├── layout.tsx
    │   ├── not-found.tsx
    │   └── globals.css
    ├── components/
    │   ├── Navbar.tsx
    │   ├── Footer.tsx
    │   ├── AuditForm.tsx
    │   ├── ResultCard.tsx
    │   ├── StatCard.tsx
    │   ├── ErrorCard.tsx
    │   ├── RecentSearches.tsx
    │   ├── SkeletonLoader.tsx
    │   └── Toast.tsx
    ├── lib/
    │   ├── types.ts
    │   ├── validation.ts
    │   ├── analyzer.ts
    │   └── fetcher.ts
    └── db/
        ├── schema.ts
        └── index.ts
```

---

## 🚀 Installation

### Prerequisites
- Node.js 18+ (for Next.js frontend)
- Java 21+ (for Spring Boot backend)
- PostgreSQL 14+ (for Next.js)
- MongoDB 6.0+ (for Spring Boot)

### Next.js Frontend Setup

```bash
# Install dependencies
npm install

# Configure database
# Edit .env file with your PostgreSQL connection
DATABASE_URL=postgresql://user:pass@localhost:5432/pagepulse

# Push database schema
npx drizzle-kit push

# Start development server
npm run dev

# Build for production
npm run build
npm start
```

### Spring Boot Backend Setup

```bash
cd backend

# Configure MongoDB in application.properties
# spring.data.mongodb.uri=mongodb://localhost:27017/pagepulse

# Build
mvn clean install

# Run
mvn spring-boot:run
# or
java -jar target/page-pulse-backend-1.0.0.jar
```

---

## 📡 API Documentation

### Base URL
```
http://localhost:3000/api  (Next.js)
http://localhost:8080/api  (Spring Boot)
```

### Endpoints

#### POST /api/audit

**Request:**
```json
{
  "url": "https://example.com"
}
```

**Success Response (200):**
```json
{
  "status": 200,
  "responseTime": 125,
  "title": "Example Domain",
  "metaDescription": "Example website description",
  "h1Count": 1,
  "missingAltImages": 2,
  "wordCount": 350
}
```

**Error Response (400/408/502/etc):**
```json
{
  "timestamp": "2025-01-15T10:30:00.000Z",
  "status": 400,
  "error": "Invalid URL",
  "message": "Please provide a valid HTTP or HTTPS URL"
}
```

#### GET /api/recent

**Response:**
```json
[
  {
    "id": 1,
    "url": "https://example.com",
    "status": 200,
    "responseTime": 125,
    "title": "Example Domain",
    "createdAt": "2025-01-15T10:30:00.000Z"
  }
]
```

#### GET /api/health

**Response:**
```json
{ "ok": true }
```

### Error Codes

| Status | Error | Cause |
|--------|-------|-------|
| 400 | Invalid URL | Missing, empty, or malformed URL |
| 408 | Connection Timeout | Request exceeded 15s |
| 415 | Unsupported Content Type | Non-HTML response |
| 495 | SSL Error | Invalid certificate |
| 502 | Unknown Host | DNS resolution failed |
| 502 | Host Unreachable | Connection refused |
| 500 | Internal Server Error | Unexpected error |

---

## 🧪 Running Tests

### Next.js Frontend Tests
Run unit tests for the HTML parsing and analysis logic using Vitest:
```bash
# Run unit tests once
npm run test

# Run unit tests in watch mode
npx vitest
```

### Spring Boot Backend Tests
Run JUnit/Mockito unit tests for the Java backend:
```bash
cd backend

# Run all unit tests
mvn test

# Generate coverage report using JaCoCo
mvn test jacoco:report
```

### Next.js Static Analysis
```bash
# Verify TypeScript compilation
npm run typecheck

# Run ESLint linter rules
npm run lint
```

---

## 🚢 Deployment

### Frontend — Vercel
1. Push to GitHub
2. Import in Vercel
3. Set `DATABASE_URL` environment variable
4. Deploy

### Backend — Render
1. Create Web Service
2. Build: `cd backend && mvn clean package -DskipTests`
3. Start: `java -jar backend/target/page-pulse-backend-1.0.0.jar`
4. Set `MONGODB_URI` environment variable

---

## 🧠 Three Design Decisions

### 1. Dual Architecture (Next.js + Spring Boot)
The project includes both a Next.js full-stack implementation and a separate Spring Boot backend. This allows deployment flexibility — use Next.js API routes for rapid prototyping or the Spring Boot backend for enterprise Java environments.

### 2. Cheerio/Jsoup for HTML Parsing
Both stacks use robust HTML parsers (Cheerio for Node.js, Jsoup for Java) that handle malformed HTML gracefully. Server-side parsing ensures consistent results and prevents CORS issues when fetching third-party websites.

### 3. Database-Backed Recent Searches
Instead of localStorage (device-specific), audit results persist in the database. This enables cross-device history, future analytics features, and multi-user support. Write failures are non-blocking — audits succeed even if storage fails.

---

## 🔮 Future Improvements

- Lighthouse integration for performance scores
- PDF report export
- Scheduled monitoring with email alerts
- URL comparison mode
- User authentication
- Batch URL auditing
- Performance trend charts
- Custom audit rules
- API rate limiting
- Webhook notifications

---

## 📄 License

MIT License — Built for [Digital Heroes](https://digitalheroesco.com) Training Task.
