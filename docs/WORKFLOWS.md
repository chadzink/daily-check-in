# DailyCheckIn - Agile Squad Scrum Workflows & Lifecycle Guide

This document defines the official **Scrum Workflows** for the 6-Agent Agile Squad collaborating on **DailyCheckIn** (Web + Native Android). These workflows govern how work moves from initial concept and Stitch design to tested, verified, and production-ready code.

---

## 1. Squad Overview & Lifecycle Map

The 6-role squad operates across eight sequential and reactive workflows:

```mermaid
flowchart TD
    W1["1. Backlog Refinement & Scoping<br>(Story Grooming & Definition of Ready)"]
    W2["2. Sprint / Milestone Kickoff<br>(Task Breakdown & Pre-Flight Prep)"]
    W3["3. Feature Swarming & Implementation<br>(TDD, Full-Stack & Android Slicing)"]
    W4["4. Blocker Triage & Daily Standup<br>(Impediment Escalation & Routing)"]
    W5["5. QA Verification & Acceptance Gate<br>(Browser, Emulator QA & Defect Loop)"]
    W6["6. Sprint Review & Sign-Off<br>(Demo Walkthrough & Definition of Done)"]
    W7["7. Retrospective & Continuous Improvement<br>(Post-Milestone Learnings & Refinement)"]
    W8["8. Stitch Design Sync & Mobile UX Iteration<br>(Stitch Canvas <-> MOBILE_DESIGN.md <-> Android)"]

    W1 --> W2
    W2 --> W3
    W8 -. Syncs Design & Compose .-> W3
    W3 --> W5
    W3 -. Impediment Encountered .-> W4
    W4 -. Impediment Resolved .-> W3
    W5 -- "Defects / Regressions" --> W3
    W5 -- "All AC Passed" --> W6
    W6 --> W7
    W7 -. Updates Rules/Skills .-> W1
```

### Squad Role Matrix

| Role | Agent Identifier | Primary Scrum Ownership |
| :--- | :--- | :--- |
| **Product Owner & Agile Architect** | [`@product-owner`](../.agents/agents/product-owner.md) | Story Scoping, Web/Mobile Parity, Acceptance Criteria, Sprint Review |
| **Lead UI/UX & Frontend Designer** | [`@ui-designer`](../.agents/agents/ui-designer.md) | Tailwind Tokens, Stitch Canvas (`docs/MOBILE_DESIGN.md`), Accessibility |
| **Lead Software Developer** | [`@developer`](../.agents/agents/agile-developer.md) | Full-Stack Implementation (Go Echo + React SPA), Additive API Contracts, TDD |
| **Lead Android Mobile Developer** | [`@mobile-developer`](../.agents/agents/mobile-developer.md) | Native Android (`android/`, Kotlin, Jetpack Compose, Material 3), Stitch Sync |
| **DevOps & Cloud Infrastructure** | [`@devops-engineer`](../.agents/agents/devops-engineer.md) | Firebase Emulators, Docker Builds, Android Gradle CI, `adb reverse`, Cloud Run |
| **QA & Test Automation Engineer** | [`@tester`](../.agents/agents/agile-tester.md) | Go/Web/Android Suites, Browser & Emulator QA, Sanitized Reports in `test-reports/` |

---

## 2. The 8 Core Scrum & Mobile Workflows

### Workflow 1: Backlog Refinement & Story Scoping
* **Scrum Equivalence:** Backlog Refinement / Story Grooming
* **Lead Agent:** `@product-owner`
* **Collaborators:** `@ui-designer`, `@devops-engineer`
* **Trigger:** New feature request, user requirement, or initiating the next item from [`plans/ROADMAP.md`](../plans/ROADMAP.md).
* **Objective:** Deliver a complete `/plans/PLAN-<feature-name>.md` meeting the **Definition of Ready (DoR)**.

#### Procedure:
1. **Scope & Domain Alignment (`@product-owner`):**
   - Verify alignment with `SPECIFICATION.md` (DaySession, Master Task, DayTask, 4 Rows, Ritual Wizards).
   - Prevent feature creep; break large features into incremental vertical slices.
2. **Design & UX Tokens (`@ui-designer`):**
   - Specify Tailwind color tokens, component layout, and empty/loading states for web.
   - For mobile features, iterate on screens in **Stitch Canvas** (`projects/9973880088831671636`) and keep [`docs/MOBILE_DESIGN.md`](MOBILE_DESIGN.md) synced before engineering starts.
3. **Database & Infrastructure Analysis (`@devops-engineer`):**
   - Audit required Firestore indexes, emulator port readiness, and Android CI/build config impacts.
4. **Acceptance Criteria & Platform Parity (`@product-owner`):**
   - Declare Web vs. Android scope and ensure any Go `/api/*` changes are additive/backward-compatible for mobile clients.
   - Write explicit Gherkin scenarios (`Given / When / Then`) covering happy paths, edge cases, and validation rules.

#### Definition of Ready (DoR) Gate Checklist:
- [ ] User story and scope boundaries clearly defined.
- [ ] Impact on domain models (`DaySession`, `Task`, `DayTask`) documented.
- [ ] API endpoint contracts and request/response DTO schemas specified.
- [ ] UI interaction, component hierarchy, and design tokens detailed.
- [ ] Explicit Gherkin acceptance criteria written for all scenarios.

---

### Workflow 2: Sprint & Milestone Kickoff
* **Scrum Equivalence:** Sprint Planning
* **Lead Agent:** `@product-owner` (Facilitator)
* **Collaborators:** Full Squad
* **Trigger:** Ready to implement an approved plan or roadmap milestone.
* **Objective:** Establish the implementation branch, verify environment readiness, and schedule task dependencies.

#### Procedure:
1. **Branch Management:**
   - Create or switch to the milestone/feature branch: `git checkout -b feat/<milestone-or-feature>`.
2. **Environment & Emulator Health Check (`@devops-engineer`):**
   - Ensure Docker Compose is active: `docker-compose up -d`.
   - Verify Firestore (`:8085`), Auth (`:9099`), and Go backend (`:8080`) health, and seed demo data via `Makefile`.
   - For Android work, verify JDK 21 (`JAVA_HOME`), Android SDK 35, and forward ports if using an emulator/USB device (`adb reverse tcp:8080 tcp:8080 && adb reverse tcp:9099 tcp:9099`).
3. **Dependency Sequencing (`@product-owner`, `@developer`, `@mobile-developer`):**
   - Deconstruct the plan into an execution order:
     1. Models & DTOs (`internal/model/`)
     2. Firestore Repository & Queries (`internal/repository/`)
     3. Business Logic & Services (`internal/service/`)
     4. HTTP API Handlers & Routing (`internal/api/`)
     5. React Client State & UI (`frontend/src/`)
     6. Native Android DTOs, Repositories & Compose UI (`android/app/src/`) — synced with Stitch Canvas
     7. Integration, Browser & Android Emulator Verification (`test-reports/`)

---

### Workflow 3: Feature Swarming & Implementation
* **Scrum Equivalence:** Sprint Execution & Developer Pairing
* **Lead Agents:** `@developer` (Go + Web) & `@mobile-developer` (Native Android)
* **Collaborators:** `@ui-designer`, `@devops-engineer`
* **Trigger:** Kickoff completed; working through vertical slices.
* **Objective:** Clean, modular, fully tested implementation matching architectural standards across Web and Android.

#### Procedure:
1. **Backend Implementation (Go 1.23+ Echo — `@developer`):**
   - Follow strict separation: `api` $\rightarrow$ `service` $\rightarrow$ `repo` $\rightarrow$ `model`.
   - Propagate `context.Context` through all database operations and keep JSON contracts additive for mobile clients.
   - Use multi-document Firestore transactions for ritual wizards and rollover.
2. **Frontend Implementation (React 18+ / TypeScript / Tailwind CSS — `@developer`):**
   - Integrate TanStack Query keys using structured factory patterns.
   - Add optimistic updates for checkbox toggles and task reordering.
   - Format calendar dates strictly as `YYYY-MM-DD` ISO strings using `date-fns`.
   - Pair with `@ui-designer` for accessible, polished component styling.
3. **Native Android Implementation (Kotlin / Jetpack Compose / Material 3 — `@mobile-developer`):**
   - Fetch approved screen changes from Stitch Canvas (`projects/9973880088831671636`) and follow [`docs/MOBILE_DESIGN.md`](MOBILE_DESIGN.md) (`48dp` touch targets, `12sp` text floor, WCAG AA contrast, edge-to-edge insets).
   - Keep `kotlinx.serialization` DTOs and Retrofit endpoints aligned with `internal/model/` and `internal/api/`, passing device-local `YYYY-MM-DD` dates (`java.time.LocalDate`).
4. **Pre-Flight Self-Verification & Documentation Sync (`@developer` / `@mobile-developer`):**
   - Run Go unit tests: `go test -v ./...`
   - Run Frontend tests & production build: `cd frontend && npm test -- --run && npm run build && cd .. && go build ./cmd/server`
   - Run Android unit tests, debug APK build & lint: `cd android && ./gradlew testDebugUnitTest assembleDebug lintDebug`
   - Update affected project documentation (`docs/SPECIFICATION.md`, `docs/MOBILE_DESIGN.md`, `README.md`, `docs/DEPLOYMENT.md`, `docs/WORKFLOWS.md`, and `plans/ROADMAP.md`) when features, APIs, schemas, indexes, or mobile designs change.
5. **Handoff to QA:**
   - Provide summary of modified files, test command outputs, and critical web/mobile paths to `@tester`.

---

### Workflow 4: Blocker Triage & Daily Standup
* **Scrum Equivalence:** Daily Scrum & Impediment Removal
* **Participants:** All Agents + User
* **Trigger:** An agent encounters an error, missing dependency, or ambiguous specification.
* **Objective:** Rapidly classify, assign, and unblock execution without thrashing.

#### Blocker Escalation Matrix:

| Blocker Type | Example Indicator | Responsible Agent | Resolution Action |
| :--- | :--- | :--- | :--- |
| **Database / Index** | `FAILED_PRECONDITION: The query requires an index` | `@devops-engineer` | Add composite index to `firestore.indexes.json` and reload emulator. |
| **Emulator / Environment** | `connection refused on localhost:8080/8085/9099` or `adb reverse` drop | `@devops-engineer` | Restart Docker Compose emulator container or re-run `adb reverse` port forwards. |
| **UI / Stitch UX Ambiguity** | Unclear empty state, mobile layout, or Stitch screen delta | `@ui-designer` | Provide Tailwind classes or update Stitch Canvas & `docs/MOBILE_DESIGN.md`. |
| **Domain / Spec Ambiguity** | Undefined rollover behavior or Web/Android parity question | `@product-owner` | Amend Gherkin criteria in `/plans/PLAN-<feature>.md`. |
| **Backend / Web Defect** | Failing Go/Vitest test or HTTP 500 error | `@developer` | Debug service or React layer, apply fix, and re-run pre-flight checks. |
| **Android / Compose Defect** | Failing Gradle unit test, lint error, or Compose layout bug | `@mobile-developer` | Debug `android/` layer, apply fix, and re-run `./gradlew testDebugUnitTest assembleDebug lintDebug`. |

#### Standup Update Format (Matching DailyCheckIn's Model):
```markdown
### 📢 Agent Standup Update
- **Yesterday / Completed:** [Summary of completed slice or task]
- **Today / In Progress:** [Current active file or feature component]
- **Blocked:** [None / Blocker description with assigned agent]
```

---

### Workflow 5: QA Verification & Acceptance Gate
* **Scrum Equivalence:** Acceptance Testing & Quality Gate
* **Lead Agent:** `@tester`
* **Collaborator:** `@developer`
* **Trigger:** `@developer` completes pre-flight verification and requests QA handoff.
* **Objective:** Validate every Gherkin scenario, test regressions, execute browser E2E flows, and persist sign-off reports.

#### Procedure:
1. **Automated Suite Execution:**
   - Run Go integration tests with `FIRESTORE_EMULATOR_HOST=localhost:8085`.
   - Run Vitest component and hook test suites.
   - For mobile changes, run Android unit tests & lint (`cd android && ./gradlew testDebugUnitTest lintDebug`).
   - Capture sanitized outputs into `test-results/*.log`.
2. **Browser & Android Emulator E2E Journeys:**
   - Execute web user journeys (`/browser`): Morning Check-In, board reordering, checkbox completions, End-of-Day Check-Out, and Standup Export.
   - Execute Android Emulator journeys (when `android/` changed): Sign-In, Board day-stepper & collapsible rows, Backlog Pull, Task Detail Bottom Sheet, Ritual Wizards, Calendar Load-on-Board & Native Share, and Reports CSV Export (`adb exec-out screencap -p` into `test-results/screenshots/`).
3. **Defect Loop (If Acceptance Criteria Fail):**
   - File detailed defect note with: failing Gherkin scenario, expected vs. actual behavior, screenshot link, and reproduction steps.
   - Route web/backend defects to `@developer` and Android defects to `@mobile-developer`.
4. **Privacy & Path Hygiene Audit:**
   - Audit test logs and reports to guarantee zero absolute system paths (`/Users/...`, `/home/...`), zero personal identifiers (usernames, emails), and zero leaked secrets or tokens.
5. **Sign-Off Archival:**
   - Compile and persist `test-reports/QA-REPORT-<feature-name>-<YYYY-MM-DD>.md` using the standard template.

---

### Workflow 6: Sprint Review & Sign-Off (Definition of Done)
* **Scrum Equivalence:** Sprint Review & Demo
* **Participants:** `@product-owner`, `@tester`, User (Product Sponsor)
* **Trigger:** `@tester` issues an **APPROVED** QA Report.
* **Objective:** Verify the complete Definition of Done (DoD) and gain stakeholder approval for merging into `main`.

#### Definition of Done (DoD) Checklist:
- [ ] All Gherkin acceptance criteria in `/plans/PLAN-<feature>.md` pass with verifiable evidence.
- [ ] Backend code adheres to Echo layering with `ctx` propagation and standard error handling.
- [ ] Frontend code adheres to design tokens, dark/light theme, and WCAG AA contrast.
- [ ] Go unit/service tests pass: `go test -v ./...`.
- [ ] Frontend tests and production bundle build cleanly: `npm test && npm run build`.
- [ ] Single binary packages static frontend assets (`//go:embed`).
- [ ] Android tests, debug APK, and lint pass cleanly (`cd android && ./gradlew testDebugUnitTest assembleDebug lintDebug`) with zero committed production `google-services.json` or keystores.
- [ ] Test results (`test-results/`) and QA reports (`test-reports/`) strictly contain project-relative paths with zero personal info (PII) or credentials.
- [ ] Project documentation (`docs/SPECIFICATION.md`, `README.md`, `docs/DEPLOYMENT.md`, `docs/WORKFLOWS.md`, `plans/ROADMAP.md`) updated for all new features, APIs, indexes, and stack changes.
- [ ] QA sign-off report committed in `test-reports/`.
- [ ] User review approved.

---

### Workflow 7: Sprint Retrospective & Continuous Improvement
* **Scrum Equivalence:** Sprint Retrospective
* **Participants:** Full Squad & User
* **Trigger:** Completion of a major roadmap milestone (Milestones 1 through 6).
* **Objective:** Reflect on development efficiency, emulator stability, and agent handoffs; codify improvements into instructions and skills.

#### Procedure:
1. **Review Metrics & Friction Points:**
   - Review build/test durations and emulator stability.
   - Identify recurring handoff delays or specification ambiguities.
2. **Process Refinements:**
   - Update [`GEMINI.md`](../GEMINI.md) or [`docs/AGENTS.md`](./AGENTS.md) with newly established project rules.
   - Update agent definitions in [`.agents/agents/`](../.agents/agents/) to refine prompts or permissions.
   - Persist learnings via Antigravity rules or skills.

---

### Workflow 8: Stitch Design Sync & Mobile UX Iteration
* **Skill Runbook:** [`.agents/skills/mobile-stitch-sync/SKILL.md`](../.agents/skills/mobile-stitch-sync/SKILL.md)
* **Lead Agents:** `@ui-designer` & `@mobile-developer`
* **Collaborators:** `@product-owner`, `@developer` (when additive API changes are needed)
* **Trigger:** User modifies screens or tokens in Stitch Canvas (`projects/9973880088831671636`), leaves canvas comments, or requests new mobile UX explorations before coding.
* **Objective:** Keep Stitch Canvas, [`docs/MOBILE_DESIGN.md`](MOBILE_DESIGN.md), and `android/` Jetpack Compose screens cleanly synchronized without design drift.

#### Procedure:
1. **Detect Stitch Deltas (`@ui-designer`):**
   - Inspect `canvas_list` (`updateTime`), `conversation_list_messages`, and `comment_list_threads` via `StitchMCP`, then fetch updated `DESIGN.md` and screen HTML via `file_get`.
2. **Sync Design Spec & Scope (`@ui-designer`, `@product-owner`):**
   - Update [`docs/MOBILE_DESIGN.md`](MOBILE_DESIGN.md) with any changed tokens, navigation labels, or node IDs; verify whether new additive Go `/api/*` endpoints are needed.
3. **Apply to Jetpack Compose (`@mobile-developer`):**
   - Implement screen, navigation, and ViewModel updates in `android/app/src/` using `DailyCheckInTheme` tokens (`48dp` touch targets, `12sp` floor, WCAG AA contrast, edge-to-edge insets).
4. **Verify:**
   - Update JVM unit tests and run `cd android && ./gradlew testDebugUnitTest assembleDebug lintDebug`.

---

## 3. Standard Artifact Locations

| Artifact | Path / Location | Primary Owner |
| :--- | :--- | :--- |
| **Milestone Roadmap** | `plans/ROADMAP.md` | `@product-owner` |
| **Feature Plans & Scenarios** | `plans/PLAN-<feature-name>.md` | `@product-owner` |
| **Mobile Design System & Stitch Map** | `docs/MOBILE_DESIGN.md` | `@ui-designer` |
| **Workflow Runbooks & Skills** | `.agents/skills/scrum-*/SKILL.md`, `.agents/skills/mobile-stitch-sync/SKILL.md`, `.agents/skills/mobile-code-review/SKILL.md` | Squad |
| **Workflow Documentation** | `docs/WORKFLOWS.md`, `.agents/workflows/` | Squad |
| **Sign-Off QA Reports** | `test-reports/QA-REPORT-<feature>-<date>.md` | `@tester` |
| **Raw Test Logs & Evidence** | `test-results/` & `test-results/screenshots/` | `@tester` |
| **Composite Database Indexes** | `firestore.indexes.json` | `@devops-engineer` |
