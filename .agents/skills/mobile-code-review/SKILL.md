---
name: mobile-code-review
description: Use this skill when reviewing native Android Kotlin and Jetpack Compose code in android/ against clean code principles, MVVM/UDF architecture, accessibility, coroutine lifecycle safety, security hygiene, and DailyCheckIn design standards.
---

# Android Mobile Code Review

This runbook guides **`@mobile-developer`**, **`@ui-designer`**, and **`@tester`** when reviewing changes in `android/` (pull requests, milestone diffs, or pre-flight self-reviews) to keep the Kotlin / Jetpack Compose codebase clean, accessible, testable, and secure.

---

## Pre-Requisites
- Target code lives under `android/`.
- Design system reference: [`docs/MOBILE_DESIGN.md`](../../../docs/MOBILE_DESIGN.md).
- Agent standards: [`.agents/agents/mobile-developer.md`](../../agents/mobile-developer.md).

---

## Step-by-Step Review Procedure

### 1. Gather Scope
Inspect the changed Android files (e.g., `git diff -- android/` or the specific feature files under review) and note which screens, ViewModels, repositories, or Gradle configs were touched.

### 2. Audit Against the 7 Clean Code Pillars

#### A. Separation of Concerns & Unidirectional Data Flow (UDF)
- [ ] Composables in `ui/screens/` and `ui/components/` are stateless where possible: they receive data and emit event callbacks (`onClick`, `onToggleComplete`). No Retrofit calls, DataStore access, or date/business logic inside composables.
- [ ] `ViewModel` classes expose a single immutable `StateFlow<UiState>` and never hold references to `Context`, `Activity`, or `View`.
- [ ] Data access is hidden behind repository interfaces (`BoardRepository`, `AuthRepository`) in `data/repository/`.

#### B. Single Source of Truth & Immutable State
- [ ] Screen state uses immutable Kotlin `data class` / `sealed interface` definitions.
- [ ] State updates are atomic via `_uiState.update { it.copy(...) }`; no mutable lists or scattered `var` flags exposed to UI.
- [ ] Optimistic UI updates (e.g., task completion toggles) roll back cleanly on API failure and surface an error state.

#### C. Small, Reusable, Accessible Composables
- [ ] Large screens are broken into focused components accepting minimal props (avoid passing full `ViewModel` instances to child composables).
- [ ] Side effects are explicit (`LaunchedEffect`, `DisposableEffect`) and never invoked directly inside composable bodies.
- [ ] Colors, typography, and spacing use `DailyCheckInTheme` / `ui/theme/` tokens mapped from [`docs/MOBILE_DESIGN.md`](../../../docs/MOBILE_DESIGN.md) — no stray hardcoded hex values.
- [ ] Accessibility verified: `48.dp` minimum touch targets, `12.sp` minimum text size floor, WCAG AA `4.5:1` contrast on primary CTAs, meaningful `contentDescription` on icon buttons, semantic `Role` on custom clickable elements, and edge-to-edge `WindowInsets` / Back gesture handling.

#### D. Lifecycle-Aware Coroutines & Structured Concurrency
- [ ] Flows are collected in Compose with `collectAsStateWithLifecycle()`.
- [ ] Coroutines launch in `viewModelScope` (or appropriate lifecycle scope); never `GlobalScope`.
- [ ] No blocking I/O on the main thread.

#### E. Explicit Error Handling & Defensive API Boundaries
- [ ] Repository methods return `Result<T>` (or typed domain errors) instead of crashing the UI or silently swallowing exceptions.
- [ ] `kotlinx.serialization` DTOs in `data/remote/dto/` use defensive defaults (`emptyList()`, nullable optional fields) and `ignoreUnknownKeys = true` so additive Go backend changes do not break older APKs.
- [ ] Calendar dates are formatted strictly as device-local `YYYY-MM-DD` strings (`java.time.LocalDate.now(ZoneId.systemDefault())`) to prevent UTC drift.
- [ ] Historical dates (`selectedDate < today`) enforce read-only mode on Board and disable Pull-to-Today on Backlog.

#### F. Dependency Injection & Testability
- [ ] Dependencies are injected via Hilt (`AppModule.kt`) using interfaces rather than hardcoded singletons.
- [ ] Pure Kotlin logic (formatters, date utilities, state reducers) has zero Android framework imports so it runs in fast JVM unit tests.
- [ ] New or changed ViewModel behaviors, DTO parsing, or formatters have corresponding unit tests under `android/app/src/test/`.

#### G. Security & Build Hygiene
- [ ] No hardcoded secrets, API keys, or committed `android/local.properties`, production `google-services.json`, or `.jks` / `.keystore` files.
- [ ] Debug-only conveniences (`USE_FIREBASE_EMULATOR`, `SHOW_DEMO_BUTTON`) are gated behind `BuildConfig` flags, never runtime guesses.
- [ ] Cleartext HTTP in `network_security_config.xml` is restricted strictly to local dev hosts (`10.0.2.2`, `localhost`, `127.0.0.1`).

### 3. Run Automated Checks
Verify the codebase compiles and passes static analysis and unit tests:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  android/gradlew -p android testDebugUnitTest assembleDebug lintDebug
```

### 4. Output Review Summary
Report findings grouped by severity with file paths and line numbers:
- **Blocker (Must Fix):** Crashes, leaked secrets, main-thread blocking, broken UDF/lifecycle, missing read-only guards, failing tests/lint.
- **Warning (Should Fix):** Hardcoded theme tokens, missing accessibility labels/`48dp` targets, non-atomic state mutations, missing unit test coverage for core logic.
- **Suggestion (Nice to Have):** Component extraction, naming clarity, minor Kotlin idiom improvements.

Conclude with a clear status: **APPROVED** or **NEEDS WORK**, plus confirmation of Gradle test/lint results.
