---
name: scrum-qa-signoff
description: Use this skill during QA Acceptance Testing to execute unit, integration, and browser E2E test suites, verify Gherkin acceptance criteria, and archive reports to test-reports/.
---

# Scrum QA Verification & Acceptance Gate

This runbook guides **`@tester`** through validating acceptance criteria, running tests against Firebase emulators, executing headless browser tests, and archiving persistent verification reports.

---

## Step-by-Step Procedure

### 1. Automated Test Execution
Run test suites with emulator variables active:
```bash
export FIRESTORE_EMULATOR_HOST="localhost:8085"
export FIREBASE_AUTH_EMULATOR_HOST="localhost:9099"

# Run Go unit and emulator integration tests
go test -v ./... | tee test-results/backend-test.log

# Run frontend tests
cd frontend && npm test -- --run | tee ../test-results/frontend-test.log

# Run Android unit tests and lint (when android/ changed)
cd ../android && ./gradlew testDebugUnitTest lintDebug | tee ../test-results/android-test.log
```

### 2. Browser & Android Emulator E2E Journeys
Execute end-to-end user journeys using headless browser tools (`/browser`) for web and Android Emulator (`adb`) for mobile:
- **Web:** Morning Check-In, 4-Row Board reordering/transitions, End-of-Day Check-Out, Standup Export.
- **Android (`android/`):** Sign-In, Board day-stepper & collapsible sections, Backlog Pull, Task Detail & Subtasks Bottom Sheet, Morning/Evening Wizards, Calendar Load-on-Board & Native Share, Reports CSV Export.
- Save screenshots to `test-results/screenshots/` (e.g., `adb exec-out screencap -p > test-results/screenshots/<name>.png`).

### 3. Defect Loop (If Acceptance Criteria Fail)
If any Gherkin scenario fails:
1. Document the failure scenario and steps to reproduce.
2. Link the error log or screenshot from `test-results/`.
3. Route web/API defects back to `@developer` and Android defects back to `@mobile-developer` with **Sign-Off Status: NEEDS WORK**.

### 4. Privacy & Path Hygiene Pre-Sign-Off Audit
Before creating or updating the sign-off report:
1. Confirm that all paths in `test-results/*.log` and markdown reports are strictly project-relative (no `/Users/...`, `/home/...`).
2. Verify zero personal data (usernames, personal emails, machine hostnames) and zero credentials or tokens exist in test artifacts.
3. Ensure any captured logs or error traces have local system paths stripped and sensitive values redacted before committing.

### 5. Archive QA Sign-Off Report
When all acceptance criteria pass and privacy guardrails are verified:
1. Compile and save the final report to:
   `test-reports/QA-REPORT-<feature-name>-<YYYY-MM-DD>.md`
2. Follow the standard template with the pass/fail verification matrix and path hygiene confirmation.
3. Mark **Sign-Off Status: APPROVED**.

