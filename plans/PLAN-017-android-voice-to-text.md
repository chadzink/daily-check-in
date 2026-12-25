# PLAN-017: Native Android Voice-to-Text Input (`RecognizerIntent`)

- **Branch Reference:** `feat/PLAN-017-android-voice-to-text` (to be created in Workflow 02)
- **Document Reference:** `plans/PLAN-017-android-voice-to-text.md`
- **Design System & Stitch Reference:** [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) ([Stitch Canvas `9973880088831671636`](https://stitch.google.com/projects/9973880088831671636))
- **Lead Agent:** `@product-owner`
- **Collaborating Agents:** `@ui-designer`, `@devops-engineer`, `@mobile-developer`, `@tester`
- **Status:** **Ready for Development — Stitch Updates Synced**

---

## 1. Feature Overview & User Stories

Add simple, native OS voice-to-text dictation to the DailyCheckIn Android app using Android's built-in speech recognition dialog (`RecognizerIntent.ACTION_RECOGNIZE_SPEECH`). This requires **zero runtime permissions** (no `RECORD_AUDIO` prompt) and delegates microphone capture, transcription, and error handling to the device's system speech service.

### Core User Stories
1. **Story 1 — Voice Capture for New Task Titles (P0):**
   *As a DailyCheckIn user on Android, I want a microphone button in the "Add Today Task" and "Add Backlog Task" dialogs so I can dictate task titles hands-free instead of typing.*
2. **Story 2 — Voice Dictation for Task Notes (P0):**
   *As a DailyCheckIn user, I want a microphone button next to the Markdown Notes input in the Task Detail bottom sheet so I can append context, links, or notes by voice (hidden or disabled when the task is read-only).*
3. **Story 3 — Voice Dictation for Check-In & Check-Out Reflections (P0):**
   *As a DailyCheckIn user, I want a microphone button for the Morning Check-In focus note and the Evening Check-Out daily reflection so I can complete my daily rituals hands-free.*
4. **Story 4 — Graceful Fallback When Speech Recognition Is Unavailable (P1):**
   *As a DailyCheckIn user on an emulator or device without a speech recognizer service, I want tapping the mic button to fail gracefully with a clear inline/snackbar message instead of crashing.*

### Scope Boundaries
- **In Scope (Strictly 5 Input Surfaces):**
  1. **Today Board → `QuickAddTaskDialog`** (`TodayBoardScreen.kt`) — task title (`trailingIcon` or inline action).
  2. **Global Backlog → `AddBacklogTaskDialog`** (`BacklogScreen.kt`) — task title.
  3. **Task Detail Bottom Sheet → Notes (Markdown)** (`TaskDetailSheet.kt`) — editable notes field (hidden in Preview mode and disabled when `target.isReadOnly`).
  4. **Morning Check-In Wizard → Morning Focus Note (Optional)** (`MorningCheckInScreen.kt`).
  5. **Evening Check-Out Wizard → Daily Reflection** (`EveningCheckOutScreen.kt`).
- **Out of Scope:**
  - Custom in-app `SpeechRecognizer` API / streaming waveform / `RECORD_AUDIO` runtime permission.
  - Task Detail title editing, subtask title inputs, or blocker reason dialog inputs.
  - Search bar dictation on Backlog / Calendar / Reports.
  - Web frontend or Go backend changes.

---

## 2. Text Insertion & Dictation Behavior Rules

Dictated text is merged with the field's existing value using a pure, unit-tested helper `mergeDictatedText(existing, dictated, mode)`:

| Surface | Field Type | Mode | Rule When Existing Text Is Non-Blank |
| :--- | :--- | :--- | :--- |
| Today Quick-Add Title | Single-line | `SPACE` | Trim dictated text; if existing is blank, use dictated; otherwise `"${existing.trimEnd()} $dictated"` |
| Backlog Quick-Add Title | Single-line | `SPACE` | Same as above |
| Task Detail Notes (Markdown) | Multi-line | `NEWLINE` | Trim dictated text; if existing is blank, use dictated; otherwise `"${existing.trimEnd()}\n$dictated"` |
| Morning Focus Note | Multi-line | `NEWLINE` | Same as above |
| Evening Daily Reflection | Multi-line | `NEWLINE` | Same as above |

- If the user cancels the system speech dialog (`RESULT_CANCELED`) or returns an empty/blank transcript list, the existing field text is **preserved unchanged** with no error shown.
- Only the first (highest-confidence) result from `RecognizerIntent.EXTRA_RESULTS` is used.

---

## 3. Domain, Model, Firestore & API Impact

- **Domain Models (`DaySession`, `Task`, `DayTask`):** No changes.
- **Firestore Collections & Composite Indexes:** No changes; no new indexes required.
- **Go Echo REST API & DTOs:** No changes. Voice-to-text populates standard local Compose text state before existing submit/save calls (`POST /api/days/:date/tasks`, `POST /api/backlog`, `PATCH /api/tasks/:id`, `POST /api/days/:date/checkin`, `POST /api/days/:date/checkout`).

---

## 4. UI Interaction & Design Token Specification (`@ui-designer`)

To stay consistent with [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) (dark glassmorphic palette, `48dp` touch targets, `12sp` floor, WCAG AA contrast):

### Reusable Component: `VoiceMicIconButton` (`ui/components/VoiceInput.kt`)
- **Icon:** `Icons.Rounded.Mic` (or `Icons.Filled.Mic`, `20.dp`–`22.dp`).
- **Minimum Touch Target:** `48.dp × 48.dp` (`IconButton` default).
- **Resting Tint:** `CoolSilver` (`#cbd5e1`) or `SkyLight` (`#38bdf8`) on dark `#020617` / `#0f172a` surfaces.
- **Disabled Tint:** `MutedSlate.copy(alpha = 0.45f)` when `enabled = false` (e.g., `isSubmitting`, `target.isReadOnly`).
- **Content Description (Accessibility):** Context-specific TalkBack label, e.g.:
  - `"Dictate task title"`
  - `"Dictate task notes"`
  - `"Dictate morning focus note"`
  - `"Dictate daily reflection"`

### Placement Across the 5 Target Surfaces (for Stitch Review)
1. **Today Board — `QuickAddTaskDialog`** (Stitch node `node_8577639984262261455` + dialog state):
   - Trailing `VoiceMicIconButton` inside the `OutlinedTextField`.
2. **Global Backlog — `AddBacklogTaskDialog`** (Stitch node `node_11405202874868177299` + dialog state):
   - Trailing `VoiceMicIconButton` inside the `OutlinedTextField`.
3. **Task Detail & Subtasks Sheet — Notes (Markdown)** (Stitch node `node_8616763087728661292`):
   - Placed in the Notes header row beside the **Edit / Preview** button (shown only when `!isPreviewNotes && !target.isReadOnly`), keeping the multi-line text field unobstructed.
4. **Morning Check-In Wizard — Morning Focus Note** (Stitch node `node_14826657659576668900`):
   - Header row with `"Morning Focus Note (Optional)"` label + `VoiceMicIconButton` above the multi-line `OutlinedTextField` (or trailing top-aligned inside the field, to be finalized in Stitch).
5. **Evening Check-Out Wizard — Daily Reflection** (Stitch node `node_3184146896610746372`):
   - Header row with `"Daily Reflection"` label + `VoiceMicIconButton` directly above the multi-line `OutlinedTextField`.

### Error / Unavailable Feedback
- If no activity resolves `RecognizerIntent.ACTION_RECOGNIZE_SPEECH` (or launching throws `ActivityNotFoundException`), show a short, non-blocking message: `"Voice input isn't available on this device."` via Android `Toast` or `Snackbar`.

---

## 5. Android Platform & DevOps Audit (`@devops-engineer`)

- **Permissions:** **None added.** Do **not** add `android.permission.RECORD_AUDIO`.
- **Package Visibility (Android 11+ / API 30–35):** Add a `<queries>` block to `android/app/src/main/AndroidManifest.xml`:
  ```xml
  <queries>
      <intent>
          <action android:name="android.speech.action.RECOGNIZE_SPEECH" />
      </intent>
  </queries>
  ```
- **Dependencies:** No new Gradle libraries required (`androidx.activity.compose.rememberLauncherForActivityResult`, `ActivityResultContracts.StartActivityForResult`, and `android.speech.RecognizerIntent` are already available).
- **CI / Verification:** Existing `android/gradlew -p android testDebugUnitTest assembleDebug lintDebug` with JDK 21 remains unchanged.

---

## 6. Gherkin Acceptance Criteria

### Scenario 1: Dictate a New Today Task Title (Happy Path)
```gherkin
Given the user is on the Today Board with an editable date selected
And the "Add Today Task" dialog is open with an empty title field
When the user taps the microphone button and speaks "Ship API timeout fix"
And the device speech recognizer returns RESULT_OK with ["Ship API timeout fix"]
Then the title field contains "Ship API timeout fix"
And the "Add Task" button is enabled
```

### Scenario 2: Append Dictated Text to an Existing Task Title
```gherkin
Given the "Add Backlog Task" dialog is open with title "Refactor auth"
When the user taps the microphone button and speaks "token refresh"
And the speech recognizer returns RESULT_OK with ["token refresh"]
Then the title field contains "Refactor auth token refresh"
```

### Scenario 3: Append Dictated Text to Multi-Line Notes & Reflections
```gherkin
Given the user is editing Notes in TaskDetailSheet with existing text "Checked logs."
When the user taps the Notes microphone button and speaks "Found null pointer in parser"
And the speech recognizer returns RESULT_OK with ["Found null pointer in parser"]
Then the Notes field contains:
  """
  Checked logs.
  Found null pointer in parser
  """
```
*(Same newline-append behavior applies to Morning Focus Note and Evening Daily Reflection.)*

### Scenario 4: User Cancels Speech Dialog
```gherkin
Given the Evening Check-Out reflection field contains "Wrapped up sprint tasks."
When the user taps the microphone button and cancels the system speech dialog
Then the reflection field still contains "Wrapped up sprint tasks."
And no error message is displayed
```

### Scenario 5: Read-Only & Preview Mode Guards
```gherkin
Given the user opens TaskDetailSheet for a read-only historical task
Then the Notes microphone button is hidden or disabled
And when the user switches an editable task's Notes to "Preview" mode
Then the Notes microphone button is hidden until returning to "Edit" mode
```

### Scenario 6: Device Has No Speech Recognition Service
```gherkin
Given the device or emulator has no activity handling RecognizerIntent.ACTION_RECOGNIZE_SPEECH
When the user taps any microphone button
Then the app does not crash
And the user sees "Voice input isn't available on this device."
```

### Scenario 7: Accessibility & Minimum Touch Target Compliance
```gherkin
Given any of the 5 voice-enabled input surfaces is rendered
Then each microphone button has a minimum touch target of 48dp x 48dp
And each microphone button exposes a descriptive TalkBack contentDescription
And no RECORD_AUDIO permission is requested or declared in AndroidManifest.xml
```

---

## 7. Definition of Ready (DoR) Checklist
- [x] User stories and strict 5-surface scope boundaries clearly defined.
- [x] Model impacts and Firestore collection mappings specified (none).
- [x] API endpoint contracts and DTO schemas defined (unchanged).
- [x] UI interaction, accessibility, and design token specifications documented.
- [x] Explicit Gherkin scenarios defined for happy and edge cases.
- [x] **Stitch Manual Update Complete** — synced updated screens (`TodayBoard.html`, `GlobalBacklog.html`, `TaskDetailSheet.html`, `MorningCheckIn.html`, `EveningCheckOut.html`) into [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) on branch `feat/PLAN-017-android-voice-to-text`.
