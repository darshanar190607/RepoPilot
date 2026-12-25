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

## Project Structure & Why It Is Organized This Way

```text
RepoPilot/
├── backend/                # Spring Boot 4.2.0 (Java 21) REST API & AI/Docker orchestration
│   └── src/main/java/com/repomind/backend/
│       ├── config/         # Spring Beans for AI client, GitHub RestClient, and CORS
│       ├── controller/     # Thin REST controllers handling HTTP routing & validation
│       ├── dto/            # Request/response payloads decoupled from DB entities
│       ├── exception/      # Custom exceptions & GlobalExceptionHandler for uniform API errors
│       ├── model/          # JPA entities mapped to Supabase PostgreSQL tables
│       ├── repository/     # Spring Data JPA interfaces for DB queries & caching
│       └── service/        # Core business logic (GitHub, filtering, AI, Docker previews)
├── frontend/               # React 19 + Vite + Tailwind CSS v4 SPA
│   └── src/
│       ├── pages/          # Route-level views (Dashboard, Analyze, Architecture, LivePreview, History, Workspace, Settings)
│       ├── components/     # Reusable UI modules grouped by domain (analysis, architecture, dashboard, preview, workspace, layout)
│       ├── services/       # Axios API clients cleanly separated from UI components
│       ├── hooks/          # Custom React hooks (useRepositoryAnalysis, useTheme)
│       ├── context/        # React Context providers (ThemeContext)
│       └── utils/          # Shared formatting & helper functions
├── infrastrucuture/        # SQL schemas (day7_schema.sql) for Supabase PostgreSQL
└── postman/                # API collections for manual endpoint testing
```

**Why this structure?**
- **Layered Backend (`controller → service → repository`):** Keeps HTTP handling, business logic, and database access cleanly separated so each layer can be unit-tested independently.
- **DTOs vs. Entities:** `dto/` objects define the exact API contract and AI JSON schema without exposing internal JPA entities (`model/`) or database schema details.
- **Domain-Grouped Frontend:** Grouping components by feature (`analysis/`, `preview/`, `workspace/`, `dashboard/`) and isolating HTTP calls in `services/` keeps React pages clean and maintainable.

---

## Important Concepts & Why They Are Used

### 1. Repository Ingestion & Smart File Filtering
- **Where:** `GitHubClientService`, `FileFilteringService`, `CodeExtractionService`, `RepositoryIngestionService`
- **Why:** Repositories contain lockfiles, binaries, images, `node_modules`, and build artifacts that waste bandwidth and confuse AI models. `FileFilteringService` strips non-source/oversized files upfront so only meaningful code and config files are extracted.

### 2. Token-Budgeted AI Context Preparation
- **Where:** `ContextPreparationService`, `RepositoryContextBuilder`
- **Why:** LLMs have finite context windows and token limits. Instead of sending an entire repository blindly, RepoMind prioritizes key files (manifests, configs, entry points, core modules) within a strict token budget so the AI produces accurate architectural insights without truncation errors.

### 3. OpenAI-Compatible Spring AI with Cloudflare Workers AI
- **Where:** `AIConfig`, `RepositoryAnalysisAIService`, `application.properties`
- **Why:** Spring AI's `spring-ai-starter-model-openai` is pointed at Cloudflare Workers AI's OpenAI-compatible endpoint (`@cf/meta/llama-3.3-70b-instruct-fp8-fast`). Using a low temperature (`0.2`) and structured output DTOs (`RepositoryAnalysisResult`, `TechStackDTO`, `ArchitectureDTO`, `ApiEndpointDTO`, `InterviewQuestionDTO`) ensures deterministic, machine-readable JSON for the frontend charts and Mermaid diagrams.

### 4. PostgreSQL `JSONB` Persistence & Analysis Caching
- **Where:** `RepositoryEntity`, `RepoAnalysis`, `RepositoryAnalysisService`, `infrastrucuture/day7_schema.sql`
- **Why:** AI analysis is relatively slow and expensive. Persisting results in Supabase PostgreSQL (`app.repositories` + `app.repo_analyses` with a `JSONB` column) lets RepoMind store rich, nested analysis reports without rigid schema migrations for every AI field, while returning cached results immediately on repeat requests.

### 5. Isolated Docker Live Previews
- **Where:** `DockerPreviewService`, `PreviewController`
- **Why:** Running untrusted GitHub repositories directly on the host machine is a security and stability risk. `DockerPreviewService` solves this with:
  - **Shallow Git Clones (`--depth 1 --filter=blob:limit=10m`):** Downloads only the latest snapshot and skips large blobs for fast startup.
  - **Framework Auto-Detection:** Inspects up to depth 2 for `package.json` (Next.js / Vite / React on `node:20-alpine`) or `index.html` (Static HTML served read-only via `nginx:alpine`).
  - **Container Hardening & Resource Limits:** Runs Node as non-root (`--user 1000:1000`), drops Linux capabilities (`--cap-drop=ALL`, `--security-opt=no-new-privileges`), caps CPU/RAM/PIDs (`--memory`, `--cpus`, `--pids-limit`), and binds only to `127.0.0.1` on an ephemeral host port.
  - **Shared NPM Cache Volume (`repomind-npm-cache`):** Reuses downloaded packages across previews to speed up `npm install` / `npm ci`.
  - **Deadlock-Free Process Execution (`runCommandWithOutput`):** Merges `stderr` into `stdout` and drains the output stream asynchronously via `CompletableFuture` while `process.waitFor(timeout)` runs—preventing OS pipe buffer deadlocks.
  - **Automatic Lifecycle Cleanup:** Tracks active sessions in a `ConcurrentHashMap`, auto-stops containers after 15 minutes via `ScheduledExecutorService`, cleans up all containers on app exit (`@PreDestroy`), and recursively deletes temp workspaces bottom-up (`Files.walk` sorted with `Comparator.reverseOrder()` so child files are deleted before parent directories).

### 6. Global Exception Handling & Input Validation
- **Where:** `GlobalExceptionHandler`, `GitHubApiException`, Jakarta `@Valid` annotations
- **Why:** Invalid GitHub URLs, missing repositories, or upstream API failures are caught centrally and returned as consistent, structured error responses that the React frontend can display cleanly.

### 7. Frontend Vite Proxy & Backend CORS
- **Where:** `frontend/vite.config.js`, `CorsConfig.java`
- **Why:** Proxying `/api` in Vite to `http://localhost:8080` avoids cross-origin friction during local development, while `CorsConfig` allows controlled cross-origin requests when the frontend and backend run on separate origins.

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

### Day 10 — Security Scanning & Dependency Analysis
- **Dependency Vulnerability Scanner:** `NpmScanner`, `MavenScanner`, `PythonScanner`, and `VulnerabilityService` query OSV.dev (`/v1/querybatch`, `/v1/vulns/{id}`) for `package-lock.json`, `package.json`, `pom.xml`, and `requirements.txt`.
- **Secret & Config Scanners:** `SecretPatternScanner` (with mandatory secret masking and entropy checks) and `DockerConfigScanner` (Dockerfile, `docker-compose`, Kubernetes YAML, `.gitignore`, Terraform).
- **Risk Scoring & Persistence:** `RiskScoringService` (weighted 0–100 score), `SecurityAnalysisService`, `SecurityController` (`/api/v1/security/*`), `infrastrucuture/day10_schema.sql`, and `SecurityDashboard.jsx`.

### Day 11 — Automated Testing & Performance Intelligence
- **Framework Detection & Isolated Execution:** `TestFrameworkDetector` (JUnit, Vitest, Jest, Pytest) and `DockerTestExecutionService` (`--network=none`, non-root `1000:1000`, CPU/RAM limits, 5-minute timeout, automatic cleanup).
- **Result Parsing, Performance & AI Analysis:** `TestResultParser` (JUnit XML + console, Pytest, Jest, Vitest), `TestPerformanceAnalyzer`, and `AITestFailureAnalyzer` (using Spring AI `ChatClient`).
- **Persistence, API & UI:** `infrastrucuture/day11_schema.sql`, `TestingRunRepository`, `TestingController` (`/api/v1/testing/*`), and `TestingCenter.jsx` (`/testing`).

### Day 12 — CI/CD, Containerization & Quality Gate Automation
- **GitHub Actions Workflows (`.github/workflows/`):**
  - `ci.yml`: Runs backend unit tests, Maven JAR packaging, optional SonarQube Quality Gate (`-Dsonar.qualitygate.wait=true` when `SONAR_TOKEN` and `SONAR_HOST_URL` secrets are set), and frontend `npm run lint` + `npm run build`.
  - `security.yml`: Runs Gitleaks secret detection, Trivy filesystem/misconfiguration scanning (`CRITICAL,HIGH`), and `npm audit --audit-level=high`.
  - `docker-publish.yml`: Builds and pushes `repomind-backend` and `repomind-frontend` multi-stage Docker images to GitHub Container Registry (`ghcr.io`).
- **Containerization:** Multi-stage non-root `backend/Dockerfile`, Nginx-served `frontend/Dockerfile` (+ `frontend/nginx.conf`), and root `docker-compose.yml`.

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

### 3. Full Stack via Docker Compose
```powershell
docker compose up --build
```
Starts `repomind-backend` (`8080`) with `/actuator/health` check and `repomind-frontend` (`5173`).
