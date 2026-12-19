---
name: scrum-blocker-triage
description: Use this skill when an agent encounters an execution impediment, missing database index, emulator outage, or specification ambiguity requiring rapid escalation and resolution.
---

# Scrum Blocker Triage & Impediment Resolution

This runbook defines the escalation procedure when an agent hits an execution blocker during development or testing.

---

## Escalation Matrix

| Symptom / Blocker | Category | Responsible Agent | Immediate Action |
| :--- | :--- | :--- | :--- |
| `FAILED_PRECONDITION: requires an index` | Database Index | `@devops-engineer` | Update `firestore.indexes.json` with composite index fields; restart emulator. |
| `connection refused on :8080, :8085, or :9099` or `adb reverse` drop | Emulator / Android Net | `@devops-engineer` | Check `docker-compose ps`, restart emulator container, or re-run `adb reverse`. |
| Missing component state, styling gap, or Stitch screen delta | Design / UX | `@ui-designer` | Provide Tailwind classes or update Stitch Canvas & `docs/MOBILE_DESIGN.md`. |
| Undefined edge case or Web/Android parity conflict | Domain / Spec | `@product-owner` | Amend Gherkin criteria in `/plans/PLAN-*.md`. |
| Failing Go/Web test or HTTP 500 error | Backend / Web Defect | `@developer` | Debug root cause, apply fix, and re-run pre-flight tests. |
| Failing Android Gradle test, lint error, or Compose bug | Android Defect | `@mobile-developer` | Debug `android/`, apply fix, and re-run `./gradlew testDebugUnitTest assembleDebug lintDebug`. |

---

## Blocker Logging Procedure
When blocked, the encountering agent should immediately report:
```markdown
### 🛑 Blocker Notice
- **Encountering Agent:** [@agent]
- **Blocked On:** [Summary of failure / error message]
- **Category:** [Database / Infrastructure / Design / Spec / Code]
- **Assigned To:** [@target-agent]
- **Proposed Resolution / Unblock Requirement:** [What is needed to proceed]
```
The assigned agent resolves the impediment and notifies the squad before work resumes.
