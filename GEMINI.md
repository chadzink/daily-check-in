# DailyCheckIn - Project Instructions & Guidelines

## 1. Project Overview
DailyCheckIn is a daily execution and morning/evening ritual tool for tech workers combining Scrum principles (**Yesterday**, **Today**, **Blocked**, **Backlog**) with date-based session tracking and multi-day task persistence.

### Key Architectural Concepts
1. **Days as First-Class Sessions (`DaySession`):**
   - Each workday has explicit lifecycle timestamps: `check_in_at` (morning check-in) and `check_out_at` (evening reflection).
2. **Dual Task Model:**
   - **Master Task (`Task`):** Persistent entity containing title, description, tags, backlog priority rank, archive state, and overall completion state. Unassigned tasks in this pool form the **Global Backlog**.
   - **Day-Task Association (`DayTask`):** Binds a task committed to a specific `DaySession`, capturing row status (`YESTERDAY`, `TODAY`, `BLOCKED`), completion status & timestamp, priority order, and blocker reasons.
3. **The 4 Execution Rows:**
   - **Yesterday:** Read-only accomplishments completed on the prior active workday (`is_completed = true`).
   - **Today:** Actively prioritized list (1..N order) targeted for the current workday with instant completion timestamps.
   - **Blocked:** Tasks waiting on external dependencies with explicit blocker reason notes.
   - **Backlog:** Persistent, cross-day pool of unscheduled master tasks that can be prioritized and pulled into Today.
4. **Ritual Wizards:**
   - **Morning Check-In:** Automated rollover of incomplete tasks, review of yesterday's accomplishments, and backlog pull prioritization.
   - **End-of-Day Check-Out:** Review incomplete tasks, demote unfinished work back to the global backlog or roll over, and record daily reflections.
5. **Interactive Calendar & Standup Export:**
   - Interactive month-view calendar with daily check-in status indicators and historical jump-to-date navigation.
   - 1-click formatted Markdown export for Slack, Teams, or email standups.

---

## 2. Multi-Agent Collaboration Squad & Workflow

When building or updating features, agents in `.agents/agents/` collaborate in a 6-role agile squad:

| Agent | Role | Key Output / Artifact |
| :--- | :--- | :--- |
| **`@product-owner`** | Product Owner & Agile Architect | Authored `/plans/PLAN-<feature-name>.md` with Gherkin acceptance criteria |
| **`@ui-designer`** | Lead UI/UX & Frontend Designer | Tailwind design tokens, Stitch Canvas designs (`docs/MOBILE_DESIGN.md`), and UX flows |
| **`@developer`** | Lead Software Developer | Full-stack Go Echo backend (`model` $\rightarrow$ `repo` $\rightarrow$ `service` $\rightarrow$ `api`) + React SPA logic |
| **`@mobile-developer`** | Lead Android Mobile Developer | Native Android app in `android/` (Kotlin, Jetpack Compose, Material 3, Firebase Auth SDK) |
| **`@devops-engineer`** | DevOps & Cloud Infrastructure | Firebase Emulators, `Dockerfile` multi-stage build, `firestore.indexes.json`, Android CI/CD |
| **`@tester`** | QA & Test Automation Engineer | Unit, integration, `/browser` E2E & Android emulator validation with reports in `test-reports/` |

### Collaboration Lifecycle & Scrum Workflows

For detailed procedures and runbooks, see [docs/WORKFLOWS.md](docs/WORKFLOWS.md) and [.agents/workflows/](.agents/workflows/).

```text
1. Backlog Refinement & Scoping    [@product-owner, @ui-designer, @devops-engineer] -> /plans/PLAN-*.md (DoR)
2. Sprint / Milestone Kickoff      [Squad] -> Branch setup & emulator health check
3. Feature Swarming & Dev          [@developer, @ui-designer] -> Clean code & pre-flight checks
4. Blocker Triage & Daily Standup  [Squad] -> Escalation & impediment resolution
5. QA Verification & Quality Gate  [@tester] -> Emulator & /browser validation; test-reports/
6. Sprint Review & Sign-Off        [@product-owner, @tester, User] -> Definition of Done (DoD)
7. Retrospective & Continuous Imp. [Squad] -> Refine rules, skills, and prompts
```


---

## 3. Tech Stack & Directory Structure

### Backend (Go 1.23+)
- **Framework:** Echo v4
- **Database & Auth:** Google Cloud Firestore & Firebase Authentication (Admin SDK)
- **Static Assets:** `go:embed` embedding production Vite bundle from `frontend/dist`
- **Structure:**
  - `cmd/server/main.go` — Echo server entrypoint, middleware wiring, and graceful shutdown
  - `internal/model/` — Go data structs, DTOs, and API envelopes
  - `internal/repository/` — Firestore repositories and data access logic
  - `internal/service/` — Core business logic (check-in/out wizards, rollover rules, standup generator)
  - `internal/api/` — HTTP handlers and router configuration
  - `internal/middleware/` — Firebase auth validation and structured request logging

### Frontend (React 18+ / TypeScript)
- **Tooling & Libraries:** Vite, Tailwind CSS, TanStack Query (React Query), `@hello-pangea/dnd`, `lucide-react`, `date-fns`
- **Structure:**
  - `frontend/src/api/` — Typed API client with JWT injection
  - `frontend/src/components/` — UI components (Board, Calendar, Wizards, Task items)
  - `frontend/src/context/` — AuthContext and DateContext
  - `frontend/src/hooks/` — TanStack Query data hooks
  - `frontend/src/App.tsx` — Main application layout and routing
  - `frontend/src/main.tsx` — Application entrypoint

### Mobile App (Native Android — Kotlin / Jetpack Compose)
- **Tooling & Libraries:** Kotlin 2.0+, Jetpack Compose, Material 3, Navigation Compose, Hilt, Retrofit/OkHttp, `kotlinx.serialization`, Firebase Auth Android SDK, DataStore, WorkManager
- **Design System:** [`docs/MOBILE_DESIGN.md`](docs/MOBILE_DESIGN.md) (synced with Stitch Project `9973880088831671636`)
- **Structure (`android/`):**
  - `app/src/main/java/.../ui/theme/` — Material 3 theme tokens (`Color.kt`, `Type.kt`, `Theme.kt`)
  - `app/src/main/java/.../ui/screens/` — Compose screens (Login, Today Board, Backlog, Wizards, Calendar, Reports) and Bottom Sheets
  - `app/src/main/java/.../data/remote/` — Retrofit API interfaces, DTOs, and Firebase JWT `AuthInterceptor`
  - `app/src/main/java/.../data/repository/` — Offline-resilient repositories and DataStore preferences

---

## 4. Development & Testing Commands

### Prerequisites
- Docker & Docker Compose (for Firebase Local Emulators)
- Go 1.23+
- Node 20+ & `npm` / `pnpm`
- Android Studio (includes Android SDK API 35, ARM64 Emulator, `adb`, and JDK 17) — for `android/` development on macOS

### Local Development Setup
```bash
# Start Firebase Local Emulators (Firestore & Auth)
docker-compose up -d

# Run Go Backend (configure emulator host variables)
export FIRESTORE_EMULATOR_HOST="localhost:8085"
export FIREBASE_AUTH_EMULATOR_HOST="localhost:9099"
go run ./cmd/server

# Run Frontend Dev Server (Vite dev server proxying /api to Go backend)
cd frontend && npm run dev
```

### Running Tests & Validation
```bash
# Run Go unit and integration tests
go test -v ./...

# Run Frontend tests
cd frontend && npm test

# Validate production build & single-binary packaging
cd frontend && npm run build
go build -o bin/dailycheckin ./cmd/server

# Run Android unit tests & debug APK build (when android/ is scaffolded)
cd android && ./gradlew testDebugUnitTest assembleDebug

# Forward local backend & Firebase Auth emulator ports to Android Emulator / USB device
adb reverse tcp:8080 tcp:8080 && adb reverse tcp:9099 tcp:9099
```

---

## 5. Definition of Done (DoD) & Standards
- [ ] Idiomatic Go code formatting (`gofmt`, standard error handling with context propagation).
- [ ] Strict separation of concerns (no direct Firestore queries in HTTP handlers; business logic isolated in `internal/service/`).
- [ ] UI adheres to `@ui-designer` Tailwind design system and supports keyboard accessibility and dark/light themes.
- [ ] Firebase emulator and multi-stage Docker builds pass cleanly without warnings.
- [ ] All acceptance criteria defined in `/plans/` are verified with automated tests or browser validation, and saved in `test-reports/`.
- [ ] Test results (`test-results/`) and reports (`test-reports/`) contain only project-relative paths with no absolute filesystem paths, personal user identifiers, or sensitive credentials.
- [ ] Production build succeeds and embeds the frontend SPA into the Go binary (`go:embed`).
- [ ] Go API array responses initialize slice fields as empty slices (`make([]T, 0)`) so they serialize as `[]` instead of `null`.
- [ ] Firestore queries use batch operations (`client.GetAll` / `client.Batch`) to prevent N+1 query patterns during document joins.
- [ ] Frontend code passes strict TypeScript compilation without unused import warnings (`npm run build`).
- [ ] UI components consuming query state use defensive optional chaining (`data?.field || []`) to prevent uncaught exceptions during partial loads or test mock isolation.
- [ ] Test log sanitization scripts run with explicit target file paths to guarantee path hygiene without stdin blocking.
- [ ] Session entity deletion or status mutations defensively support matching by either document ID or referenced master entity ID (`dt.ID == id || dt.TaskID == id`) to guard against silent Firestore deletion failures.
- [ ] Headless browser automation test scripts specify explicit user data profiles (`--user-data-dir=/tmp/...`) to prevent CDP context collisions on shared debugging ports.
- [ ] React components consuming domain contexts defensively handle missing providers (`try/catch` fallback or optional fallback props) to preserve unit test isolation.
- [ ] Frontend test files (`*.test.tsx`) omit unused `import React` to satisfy strict `noUnusedLocals` TypeScript checks (`npm run build`).
- [ ] Container build stages must match or exceed the Go version defined in `go.mod` (Go 1.25+).
- [ ] Static asset routers and healthcheck endpoints must support both `GET` and `HEAD` requests to ensure compatibility with container health checks and CDN/monitoring probes.
- [ ] Embedded static file servers must distinguish caching headers: immutable caching (`public, max-age=31536000, immutable`) for hashed `/assets/*` files, and `no-cache` for root `index.html` to prevent stale client bundles.
- [ ] `Yesterday` accomplishments must be resolved dynamically from the most recent prior day with non-`YESTERDAY` completed tasks (`dt.Status != model.StatusYesterday && dt.IsCompleted`), never persisted as duplicated `StatusYesterday` `DayTask` records, and reporting/calendar aggregations must ignore legacy `StatusYesterday` records.
- [ ] Embedded arrays on Firestore documents (such as `Task.Subtasks`) must normalize `nil` slices to `make([]T, 0)` immediately after `DataTo` decoding so legacy documents serialize as `[]` rather than `null`.
- [ ] Date-sensitive guards and backlog exclusion filters (e.g., past-date pull guard, `date >= today` committed-task exclusion) must accept client local `today` (`YYYY-MM-DD`) with a UTC fallback to avoid timezone drift.
- [ ] Android builds (`cd android && ./gradlew testDebugUnitTest assembleDebug lintDebug`) must pass cleanly using JDK 17–21 (`JAVA_HOME`) without committed production `google-services.json` secrets or release keystores.
- [ ] Android UI screens must adhere to [`docs/MOBILE_DESIGN.md`](docs/MOBILE_DESIGN.md) (`48dp` minimum touch targets, `12sp` minimum text size, WCAG AA contrast, edge-to-edge safe areas), and Stitch UX edits must be synced via `.agents/skills/mobile-stitch-sync/SKILL.md`.



