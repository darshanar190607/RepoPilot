# RepoMind — AI-Powered GitHub Repository Analyzer

> **Understand. Analyze. Explore.**
> RepoMind is a full-stack platform built with **React + Vite + Tailwind CSS** and **Spring Boot (Java 21)** that ingests GitHub repositories, analyzes codebases with **Cloudflare Workers AI**, persists reports in **Supabase PostgreSQL**, visualizes architecture with **Mermaid**, and supports isolated **Docker-based Live Previews**.

---

## Tech Stack

- **Frontend:** React (JavaScript/JSX), Vite, Tailwind CSS v4, React Router DOM, Axios, Lucide React, Recharts, Mermaid
- **Backend:** Spring Boot 4.2.0 (Java 21), Spring Web, Spring Data JPA (Hibernate), Jakarta Validation, Spring AI (OpenAI-compatible Cloudflare Workers AI)
- **Database:** Supabase PostgreSQL (`app.repositories` and `app.repo_analyses` with JSONB storage)
- **Runtime Isolation:** Docker Engine (resource-limited preview containers)

---

## Day-by-Day Progress (Day 1 – Day 7)

### Day 1 — Project Foundation & GitHub Integration Setup
- Initialized the Spring Boot backend (`com.repomind.backend`) on Java 21 with Maven Wrapper (`mvnw`).
- Configured `GitHubConfig` and `GitHubClientService` using `RestClient` to fetch repository metadata, branches, and file trees from the GitHub REST API.
- Added request/response DTOs (`RepositoryRequest`, `RepositoryTreeResponse`, `RepositoryFileDto`) with `@Valid` GitHub URL pattern validation and `GlobalExceptionHandler`.

### Day 2 — Repository Ingestion & Smart File Filtering
- Implemented `FileFilteringService` to exclude binary, lock, build, and oversized files while retaining relevant source and configuration files.
- Implemented `CodeExtractionService`, `EnvironmentDetectionService`, and `RepositoryIngestionService`.
- Exposed REST endpoints under `/api/v1/repository`:
  - `POST /api/v1/repository/ingest` — returns repository metadata and filtered file tree.
  - `POST /api/v1/repository/extract` — extracts filtered source file contents.

### Day 3 — AI Context Preparation & Cloudflare Workers AI Integration
- Implemented `ContextPreparationService` and `RepositoryContextBuilder` to assemble token-budgeted code context (`POST /api/v1/repository/context`).
- Configured `AIConfig` and `RepositoryAnalysisAIService` to connect to Cloudflare Workers AI.
- Defined structured analysis DTOs (`RepositoryAnalysisResult`, `TechStackDTO`, `ArchitectureDTO`, `ApiEndpointDTO`, `InterviewQuestionDTO`) including Mermaid diagram generation.

### Day 4 — Database Persistence & Analysis Caching
- Modeled the `RepoAnalysis` JPA entity mapped to `app.repo_analyses` (`UUID` primary key, `repo_url`, `repo_name`, `analysis_status`, `jsonb` `analysis_result`, `created_at`).
- Added `RepoAnalysisRepository` and `RepositoryAnalysisService` to cache completed analyses in Supabase PostgreSQL and return cached results on repeat requests.
- Exposed `POST /api/v1/repository/analyze` via `RepositoryAnalysisController`.

### Day 5 — Full React Frontend, History, Architecture & Docker Preview
- **Frontend Foundation:** Created `frontend/` with Vite (`react` JS template), Tailwind CSS v4 (`@tailwindcss/vite`), React Router DOM, Axios, Lucide React, Recharts, and Mermaid.
- **Design System & Theme:** Configured light/dark theme switching (`ThemeContext`) persisted in `localStorage`, plus a responsive `Sidebar`, `Topbar`, and `MainLayout`.
- **6 Application Pages:**
  - **Dashboard (`/`):** Real persisted metrics, `RecentAnalyses`, `RepositoryOverview`, Recharts `ActivityChart`, and `QuickInsights`.
  - **Analyze (`/analyze`):** GitHub URL + optional branch validation, `githubService.ingestRepository`, `GitHubMetadataCard` (with expandable file tree), `AnalysisResults`, loading/error/retry states, and `.json` report download.
  - **Live Preview (`/live-preview`):** Multi-viewport switcher (Desktop / Tablet / Mobile), refresh, start/stop, open in new tab, status polling, and Docker container integration (`PreviewController` + `DockerPreviewService`).
  - **History (`/history`):** Connected to `GET /api/v1/analysis/history` and `DELETE /api/v1/analysis/{id}` with search, status filter, date sorting, pagination, and report download.
  - **Architecture (`/architecture`):** Live Mermaid SVG diagram renderer (`MermaidDiagram.jsx`), discovered API endpoints, components, data flow, and `.mmd` export.
  - **Settings (`/settings`):** Light/Dark/System theme controls, API configuration status (`BackendStatus` via `GET /api/v1/health`), and preferences.
- **Backend Connectivity & CORS:** Configured Vite `/api` proxy to `http://localhost:8080`, `CorsConfig`, and `ApiHealthController`.

### Day 6 & Day 7 — Stateful Persistence, Schema Reconciliation & History Flow
- **Supabase PostgreSQL Schema (`infrastrucuture/day7_schema.sql`):**
  - Created `app.repositories` (`id`, `repo_url`, `repo_name`, `owner`, `default_branch`, `language`, `created_at`) with Row Level Security (RLS) enabled.
  - Reconciled `app.repo_analyses` with `repository_id` foreign key (`ON DELETE CASCADE`), `status`, `result` (`JSONB`), `commit_sha`, and retrieval indexes (`idx_repo_analyses_repository_id`, `idx_repo_analyses_created_at`).
- **Backend Persistence:**
  - Added `RepositoryEntity` and `RepositoryEntityRepository` alongside `RepoAnalysis` and `RepoAnalysisRepository`.
  - Updated `RepositoryAnalysisService` to upsert `app.repositories`, persist `COMPLETED` and `FAILED` analyses in `app.repo_analyses`, and return cached results on repeat requests.
  - Enriched `AnalysisHistoryController` (`GET /api/v1/analysis/history`, `GET /api/v1/analysis/{id}`, `DELETE /api/v1/analysis/{id}`) with repository metadata (`owner`, `defaultBranch`, `language`, `commitSha`).
- **Frontend History & Details:**
  - Connected `History.jsx` and `RecentAnalyses.jsx` to `/architecture?id={id}` so refreshing the Analysis Details view reloads the exact persisted analysis from `/api/v1/analysis/{id}`.

---

## Backend API Endpoints

| Method | Endpoint | Purpose |
| :--- | :--- | :--- |
| `GET` | `/api/v1/health` | Backend health check |
| `POST` | `/api/v1/repository/ingest` | Validate & fetch GitHub repo tree |
| `POST` | `/api/v1/repository/extract` | Extract filtered source files |
| `POST` | `/api/v1/repository/context` | Prepare AI-ready repository context |
| `POST` | `/api/v1/repository/analyze` | Run AI analysis & persist in DB |
| `GET` | `/api/v1/analysis/history` | List persisted repository analyses |
| `GET` | `/api/v1/analysis/{id}` | Fetch a single persisted analysis |
| `DELETE` | `/api/v1/analysis/{id}` | Delete a persisted analysis |
| `POST` | `/api/v1/preview/start` | Launch isolated Docker preview |
| `GET` | `/api/v1/preview/{id}/status` | Check preview container status |
| `POST` | `/api/v1/preview/{id}/stop` | Stop & clean up preview container |

---

## Running Locally

### 1. Backend (Spring Boot)
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```
Runs on `http://localhost:8080`.

### 2. Frontend (React + Vite)
```powershell
cd frontend
npm install
npm run dev
```
Runs on `http://localhost:5173` (proxies `/api` to `http://localhost:8080`).
