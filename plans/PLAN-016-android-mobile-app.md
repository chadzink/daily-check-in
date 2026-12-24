# PLAN-016: Native Android Mobile Application (Kotlin + Jetpack Compose)

- **Branch Reference:** `feat/PLAN-016-android-mobile-app`
- **Document Reference:** `plans/PLAN-016-android-mobile-app.md`
- **Design System & Stitch Reference:** [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) ([Stitch Canvas `9973880088831671636`](https://stitch.google.com/projects/9973880088831671636))
- **Lead Agent:** `@product-owner`
- **Collaborating Agents:** `@mobile-developer`, `@ui-designer`, `@developer`, `@devops-engineer`, `@tester`
- **Status:** **Ready for Development (DoR Met)**

---

## 1. Feature Overview & User Stories

DailyCheckIn is expanding from a single-binary web application to a **native Android mobile application** located in `android/` built with **Kotlin**, **Jetpack Compose**, and **Material 3**. The Android app connects directly to the existing Go Echo `/api/*` backend using Firebase Authentication Bearer JWTs and implements the 8 Stitch-approved mobile screens documented in [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md).

### Core User Stories
1. **Story 1 — Native Authentication & Local Emulator Support (P0):**
   *As a DailyCheckIn user on Android, I want to sign in with my Firebase email/password credentials (and use a demo-account shortcut in debug builds against the local Firebase Auth Emulator), so that my daily sessions sync seamlessly with the web app.*
2. **Story 2 — Today Execution Board & Collapsible Scrum Rows (P0):**
   *As a daily user on my phone, I want a thumb-friendly Today Board showing my Check-In status, collapsible **Today**, **Blocked**, and **Yesterday** sections, completion checkboxes, subtask progress chips, and a quick-add FAB, so that I can track daily execution on the go.*
3. **Story 3 — Global Backlog & 1-Tap Pull to Today (P0):**
   *As a daily user, I want a dedicated **Backlog** tab where I can search, create, prioritize, and pull unscheduled tasks into Today with a single tap (disabled on past read-only dates).*
4. **Story 4 — Task Detail, Subtasks, Notes & Rescheduling Bottom Sheet (P1):**
   *As a daily user, I want tapping a task to open a Material 3 modal bottom sheet where I can edit the title, toggle/add subtasks, edit Markdown notes, reschedule to a future date, block with a reason, or demote to Backlog.*
5. **Story 5 — Full-Screen Morning Check-In & Evening Check-Out Wizards (P1):**
   *As a daily user, I want stepped full-screen Android flows for Morning Check-In (rollover triage with `KEEP_BLOCKED` preservation + backlog pull) and Evening Check-Out (rollover/demote unfinished work + daily reflection).*
6. **Story 6 — Interactive Calendar, Native Standup Share & Reports (P1):**
   *As a daily user, I want a **Calendar** tab with daily status dots, historical read-only date jumping, 1-tap Android Native Share Sheet standup export (`Intent.ACTION_SEND`), and a **Reports** tab with KPI cards, completed history, and CSV export.*
7. **Story 7 — Local Ritual Reminders (P2 / Phase 4):**
   *As a daily user, I want optional scheduled local Android notifications via `WorkManager` reminding me to complete my Morning Check-In and Evening Check-Out.*

### Scope Boundaries
- **In Scope:**
  - Native Android app in `android/` (`minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`, Kotlin 2.0+, Jetpack Compose, Material 3, Hilt, Retrofit/OkHttp, `kotlinx.serialization`, Firebase Auth Android SDK, DataStore, WorkManager).
  - Full consumption of the existing Go Echo `/api/*` REST API (zero breaking changes to web consumers).
  - All 8 Stitch-designed screens (`docs/MOBILE_DESIGN.md`) with edge-to-edge safe areas, `48dp` touch targets, `12sp` text floor, and WCAG AA contrast.
  - Android CI workflow (`.github/workflows/android-ci.yml`) running `./gradlew testDebugUnitTest assembleDebug lintDebug`.
- **Out of Scope (Future Plans):**
  - iOS / Kotlin Multiplatform (KMP) shared module.
  - Full offline write-sync queue (read-only offline caching is in scope; mutations require network with clear retry feedback).
  - Android Home Screen Glance Widgets (deferred to `PLAN-017`).
  - Google Play Store automated release lane (manual/internal track first).

---

## 2. Architecture & Backend Contract

### 2.1 Existing Go Echo API Reuse (Zero Breaking Changes)
The existing backend in `cmd/server/main.go` and `internal/api/` already exposes stateless Bearer-authenticated JSON endpoints:
- **Health:** `GET /api/health`
- **Day Sessions:** `GET /api/days/:date`, `PATCH /api/days/:date/notes`, `POST /api/days/:date/tasks`, `POST /api/days/:date/pull`, `PUT /api/days/:date/reorder`
- **Tasks & Backlog:** `GET /api/backlog?today=YYYY-MM-DD`, `POST /api/backlog`, `PUT /api/backlog/reorder`, `PATCH /api/tasks/:id`, `POST /api/tasks/:id/move`, `DELETE /api/tasks/:id`
- **DayTask Mutations:** `PATCH /api/day-tasks/:id/complete`, `POST /api/day-tasks/:id/block`, `POST /api/day-tasks/:id/unblock`, `DELETE /api/day-tasks/:id` (demote)
- **Rituals:** `GET /api/days/:date/checkin/context`, `POST /api/days/:date/checkin`, `POST /api/days/:date/checkout`
- **Calendar, Standup & Reports:** `GET /api/calendar?month=YYYY-MM`, `GET /api/days/:date/standup`, `GET /api/reports/completed?from=...&to=...`

> **Timezone Rule:** Every date-sensitive endpoint must receive the Android device's local calendar date (`LocalDate.now(ZoneId.systemDefault())` formatted as `YYYY-MM-DD`) so past-date guards and backlog exclusions never suffer UTC drift.

### 2.2 Android Project Structure (`android/`)
```text
android/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/libs.versions.toml
└── app/
    ├── build.gradle.kts              # Debug/Release BuildConfig.API_BASE_URL & Firebase config
    └── src/
        ├── main/java/com/dailycheckin/android/
        │   ├── DailyCheckInApp.kt    # @HiltAndroidApp
        │   ├── MainActivity.kt       # Edge-to-edge Compose host
        │   ├── di/                   # Hilt modules (Network, Auth, Storage)
        │   ├── data/
        │   │   ├── remote/           # Retrofit API, AuthInterceptor, kotlinx.serialization DTOs
        │   │   ├── local/            # DataStore preferences (collapsed rows, reminder prefs)
        │   │   └── repository/       # AuthRepository, BoardRepository, RitualRepository, ReportsRepository
        │   └── ui/
        │       ├── theme/            # Color.kt, Type.kt, Theme.kt (from docs/MOBILE_DESIGN.md)
        │       ├── navigation/       # BottomNavBar (4 tabs) + NavHost + Wizard routes
        │       ├── components/       # ExecutionSectionCard, TaskCard, StatusPill, SubtaskList
        │       └── screens/
        │           ├── login/        # Stitch node_14494907494033812709
        │           ├── board/        # Stitch node_8577639984262261455
        │           ├── backlog/      # Stitch node_11405202874868177299
        │           ├── taskdetail/   # Stitch node_8616763087728661292 (ModalBottomSheet)
        │           ├── checkin/      # Stitch node_14826657659576668900
        │           ├── checkout/     # Stitch node_3184146896610746372
        │           ├── calendar/     # Stitch node_14826657659576669070
        │           └── reports/      # Stitch node_1460601393702653038
        ├── test/                     # JVM Unit & ViewModel tests (JUnit5/MockK/Turbine)
        └── androidTest/              # Compose UI & Emulator instrumentation tests
```

---

## 3. Phased Delivery Milestones

| Milestone | Scope | Stitch Screen(s) | Exit Gate |
| :--- | :--- | :--- | :--- |
| **M1 — Foundation, Auth & Today Board** | Gradle/Compose/Hilt scaffold, `DailyCheckInTheme`, Firebase Auth + Emulator wiring, Retrofit `AuthInterceptor`, Sign-In screen, Today Board (view, complete, collapse rows, add task) | `node_14494907494033812709`, `node_8577639984262261455` | `./gradlew testDebugUnitTest assembleDebug` passes; emulator logs into local Firebase Auth + loads Today Board from Go backend |
| **M2 — Backlog & Task Detail Bottom Sheet** | Backlog tab (search, create, reorder, 1-tap Pull to Today with past-date guard), Task Detail & Subtasks ModalBottomSheet (edit title, inline subtasks, Markdown notes, reschedule date picker, block/demote) | `node_11405202874868177299`, `node_8616763087728661292` | Unit + Compose tests pass; subtasks & rescheduling round-trip cleanly with Firestore |
| **M3 — Ritual Wizards (Check-In & Check-Out)** | Full-screen Morning Check-In wizard (Yesterday recap, rollover with `KEEP_BLOCKED`, backlog pull, prioritize) & Evening Check-Out wizard (unfinished task toggle, daily reflection) | `node_14826657659576668900`, `node_3184146896610746372` | End-to-end morning/evening ritual transitions verified on Android Emulator |
| **M4 — Calendar, Standup Share, Reports & Reminders** | Calendar tab with status dots & historical read-only navigation, Android Native Share Sheet (`Intent.ACTION_SEND`) for Standup Markdown, Reports tab with KPIs + CSV export, WorkManager local ritual reminders, GitHub Actions Android CI | `node_14826657659576669070`, `node_1460601393702653038` | Full QA sign-off report saved to `test-reports/`; Android CI green |

---

## 4. macOS (Apple Silicon) Local Development Prerequisites

1. Install **Android Studio** (includes JDK 17, Android SDK Platform 35, Build-Tools, `adb`, and AVD Manager).
2. Create an **ARM64-v8a** AVD (e.g., Pixel 8, API 35) in AVD Manager for native-speed emulation on Apple Silicon.
3. Start the existing local stack and forward ports to the emulator/device:
   ```bash
   docker-compose up -d
   export FIRESTORE_EMULATOR_HOST="localhost:8085"
   export FIREBASE_AUTH_EMULATOR_HOST="localhost:9099"
   go run ./cmd/server

   # Forward backend (8080) and Firebase Auth Emulator (9099) to Android Emulator / USB device
   adb reverse tcp:8080 tcp:8080
   adb reverse tcp:9099 tcp:9099
   ```
4. For debug builds, provide a non-secret local/emulator `android/app/src/debug/google-services.json` (never commit production `google-services.json` or release `.jks` keystores; add them to `.gitignore`).

---

## 5. Gherkin Acceptance Criteria

```gherkin
Feature: Native Android DailyCheckIn Experience

  Scenario: AC1 — Sign-In against local Firebase Auth Emulator
    Given the Android app is launched in debug mode with no active session
    When the user taps "Use Demo Account" and taps "Sign In"
    Then Firebase Auth authenticates against the local Auth Emulator
    And the app navigates to the Today Board with a valid Bearer token attached to API calls

  Scenario: AC2 — Today Board collapsible sections and instant completion
    Given the user is authenticated on the Today Board for today's local date
    When the user taps a task checkbox in the Today section
    Then the task toggles to completed with optimistic UI feedback and dims to 70% opacity
    And collapsing the Yesterday section persists across app restarts via DataStore

  Scenario: AC3 — Task Detail Bottom Sheet subtasks and future rescheduling
    Given the user taps a Today task card
    When the Task Detail modal bottom sheet opens
    And the user adds a new subtask and reschedules the task to tomorrow's date
    Then the subtask is persisted via PATCH /api/tasks/:id and the task moves via POST /api/tasks/:id/move
    And dismissing via the Android Back gesture closes the sheet without exiting the app

  Scenario: AC4 — Morning Check-In preserves blocked tasks
    Given the user has 1 blocked task with a blocker reason from the prior workday
    When the user completes the full-screen Morning Check-In wizard
    Then the blocked task defaults to "Keep Blocked" and retains its blocker reason on today's board

  Scenario: AC5 — Historical read-only guard and Backlog safety
    Given the user selects a past date in the Calendar tab
    Then the Today Board renders in read-only mode with completion and Check-In actions disabled
    And navigating to the Backlog tab disables "Pull to Today" while allowing Backlog CRUD

  Scenario: AC6 — Native Android Standup Share and Reports CSV Export
    Given the user opens the Calendar tab and taps "Share Standup"
    Then Android launches the native Share Sheet pre-populated with formatted Standup Markdown
    And tapping "Export CSV" on the Reports tab exports/shares the filtered completed tasks CSV
```

---

## 6. Verification & Definition of Done Checklist
- [ ] All 8 screens match [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) tokens, `48dp` touch targets, and `12sp` text floor.
- [ ] `cd android && ./gradlew testDebugUnitTest assembleDebug lintDebug` passes with zero errors.
- [ ] Existing Go tests (`go test -v ./...`) and React tests (`cd frontend && npm test`) continue to pass with zero regressions.
- [ ] No production `google-services.json` or release keystores committed to git.
- [ ] QA verification report and sanitized emulator screenshots archived in `test-reports/` and `test-results/screenshots/` (project-relative paths only).
