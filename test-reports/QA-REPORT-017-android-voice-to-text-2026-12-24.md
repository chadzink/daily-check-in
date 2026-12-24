# QA Report — PLAN-017: Native Android Voice-to-Text Input

- **Feature Plan:** `plans/PLAN-017-android-voice-to-text.md`
- **Branch:** `feat/PLAN-017-android-voice-to-text`
- **Design Reference:** `docs/MOBILE_DESIGN.md` (Stitch Project `9973880088831671636`)
- **Date:** 2026-12-24
- **Status:** **PASS (JVM Unit Tests, Debug Build & Lint Green; Live Emulator Check Pending)**

---

## 1. Automated Verification Results

Command executed (JDK 21):

```bash
android/gradlew -p android testDebugUnitTest assembleDebug lintDebug
```

| Check | Result | Details |
| :--- | :--- | :--- |
| `testDebugUnitTest` | **PASS** | 37 tests run, 0 failed, 0 skipped (including 5 new `VoiceInputTest` cases) |
| `assembleDebug` | **PASS** | Debug APK built cleanly |
| `lintDebug` | **PASS** | 0 blocking lint errors (`android/app/build/reports/lint-results-debug.html`) |
| `AndroidManifest.xml` audit | **PASS** | Declares `<queries>` for `android.speech.action.RECOGNIZE_SPEECH`; **no** `RECORD_AUDIO` permission |

---

## 2. Acceptance Criteria Coverage

| Scenario | Verification | Status |
| :--- | :--- | :--- |
| **1. Dictate new Today task title** | `QuickAddTaskDialog` wired with `rememberVoiceInputLauncher` + `VoiceMicIconButton` (`"Dictate task title"`, `VoiceAppendMode.SPACE`) | PASS (code + unit helper) |
| **2. Append to existing task title** | `VoiceInputTest` (`mergeDictatedText appends with space for task titles`) + `AddBacklogTaskDialog` | PASS |
| **3. Append to multi-line notes & reflections** | `VoiceInputTest` (`mergeDictatedText appends with newline for notes and reflections`) + `TaskDetailSheet`, `MorningCheckInScreen`, `EveningCheckOutScreen` | PASS |
| **4. Cancel / blank speech result** | `Activity.RESULT_OK` guard + `extractFirstTranscript` unit tests leave existing text unchanged | PASS |
| **5. Read-only & Preview mode guards** | `TaskDetailSheet` hides `VoiceMicIconButton` when `isPreviewNotes \|\| target.isReadOnly` | PASS (code review) |
| **6. No speech recognizer installed** | `intent.resolveActivity(packageManager)` + `ActivityNotFoundException` catch displays `"Voice input isn't available on this device."` | PASS (code review) |
| **7. Touch target & accessibility** | `VoiceMicIconButton` enforces `48.dp` size, `12.dp` rounded shape, `SkyLight` tint, descriptive `contentDescription`, zero `RECORD_AUDIO` | PASS (code review + manifest) |

---

## 3. Intentional Native Android Adaptations
- **Fallback toast vs. snackbar in modals:** In `QuickAddTaskDialog`, `AddBacklogTaskDialog`, and `TaskDetailBottomSheet`, a screen-level `SnackbarHost` can be occluded behind modal dialog/sheet windows. `rememberVoiceInputLauncher` defaults to a non-blocking `Toast` with the exact Stitch message (`"Voice input isn't available on this device."`) while supporting an optional `onUnavailable` override.
- **Live emulator / device visual check:** Automated JVM tests, build, and lint pass; testing an actual `RecognizerIntent` round-trip requires a physical Android device or emulator image with Google Speech Services installed.

---

## 4. Modified & Added Files
- `android/app/src/main/AndroidManifest.xml`
- `android/app/src/main/java/com/dailycheckin/android/ui/components/VoiceInput.kt` *(new)*
- `android/app/src/main/java/com/dailycheckin/android/ui/screens/board/TodayBoardScreen.kt`
- `android/app/src/main/java/com/dailycheckin/android/ui/screens/backlog/BacklogScreen.kt`
- `android/app/src/main/java/com/dailycheckin/android/ui/screens/taskdetail/TaskDetailSheet.kt`
- `android/app/src/main/java/com/dailycheckin/android/ui/screens/checkin/MorningCheckInScreen.kt`
- `android/app/src/main/java/com/dailycheckin/android/ui/screens/checkout/EveningCheckOutScreen.kt`
- `android/app/src/test/java/com/dailycheckin/android/ui/components/VoiceInputTest.kt` *(new)*
- `docs/MOBILE_DESIGN.md`
- `plans/PLAN-017-android-voice-to-text.md`
