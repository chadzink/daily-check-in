---
name: "DailyCheckIn"
description: "Dark-mode glassmorphic Scrum execution design system for DailyCheckIn on native Android (Material 3 / Jetpack Compose)."
stitch_project_id: "9973880088831671636"
stitch_canvas_url: "https://stitch.google.com/projects/9973880088831671636"
---

# Design System: DailyCheckIn (Android Mobile)

Extracted from the DailyCheckIn web application (`frontend/tailwind.config.js`, `frontend/src/index.css`, and board/auth/ritual components) and refined in Google Stitch for native Android (**Kotlin + Jetpack Compose + Material 3**).

### Stitch Canvas Reference

- **Stitch Project:** [DailyCheckIn Scrum Flow](https://stitch.google.com/projects/9973880088831671636) (`projects/9973880088831671636`)
- **Design System Node:** `node_2121085160986745001` (`DESIGN.md`)
- **Approved Android Screens (`412×915` portrait):**
  1. **Sign-In (Login):** `node_14494907494033812709`
  2. **Today Board (Home):** `node_8577639984262261455`
  3. **Global Backlog:** `node_11405202874868177299`
  4. **Task Detail & Subtasks Bottom Sheet:** `node_8616763087728661292`
  5. **Morning Check-In Wizard:** `node_14826657659576668900`
  6. **Evening Check-Out Wizard:** `node_3184146896610746372`
  7. **Calendar & Standup Export:** `node_14826657659576669070`
  8. **Reports & Completed History:** `node_1460601393702653038`

> **Contrast & Accessibility Notes from Stitch:** Minimum text size is clamped to a `12sp` floor (`label-sm` / `mono-sm`) and primary CTAs use solid Brand Indigo (`#4f46e5`) so white button text clears WCAG AA `4.5:1` contrast across the full button width.

---

## 1. Visual Theme & Atmosphere

Focused, dark-mode daily execution workspace for software engineers and tech workers. Built around a deep slate canvas (`#020617`) with subtle ambient indigo, sky, and violet radial glows, translucent glassmorphic cards, hairline borders, and color-coded Scrum execution states (**Yesterday**, **Today**, **Blocked**, **Backlog**). High legibility, calm density, and zero visual clutter so morning check-in and evening check-out rituals feel effortless.

## 2. Color Palette & Roles

### Primary Foundation
- **Deep Slate Canvas (`#020617`)**: Root screen background (`slate-950`) with subtle ambient radial mesh glow (indigo `15%`, sky `12%`, violet `10%`).
- **Midnight Surface (`#0f172a`)**: Secondary app surface (`slate-900`), top app bars, bottom navigation, and modal sheets.
- **Glass Panel (`#1e293b` at `70%` opacity)**: Elevated cards, execution row containers, and input fields with `12px` backdrop blur and `1px` hairline border (`rgba(255, 255, 255, 0.08)` or `#1e293b`).
- **Subtle Divider (`#1e293b` / `#334155`)**: Structural separators, card outlines, and secondary button borders.

### Accent & Interactive
- **Brand Indigo (`#6366f1` / `#4f46e5`)**: Primary brand identity, focus rings, active tab indicators, and primary solid CTA fill (`#4f46e5`) for 4.5:1 contrast.
- **Sky Electric (`#0ea5e9` / `#38bdf8`)**: Secondary brand accent, brand mark gradient end, and **Today** execution focus.
- **Brand Mark Gradient (`#4f46e5` → `#0284c7`)**: Used on brand icon badge and subtle accent highlights.

### Typography & Text Hierarchy
- **Crisp Snow (`#f8fafc` / `#ffffff`)**: Primary headings, task titles, and active navigation labels.
- **Cool Silver (`#cbd5e1`)**: Secondary body copy, button labels, and form labels.
- **Muted Slate (`#94a3b8` / `#64748b`)**: Timestamps, subtitles, empty-state messages, and inactive icons.

### Functional States (Scrum Rows & Feedback)
- **Yesterday / Completed — Emerald (`#10b981` / `#34d399`)**: Completed tasks, Checked-In badge, and active Daily Notes indicator (`10%` tint background, `20%` tint border).
- **Today / In Progress — Sky (`#0ea5e9` / `#38bdf8`)**: Active Today row header, Day in Progress pill, and Today task card accent.
- **Blocked / Pending — Amber (`#f59e0b` / `#fbbf24`)**: Blocked row header, blocker reason callouts, and Check-in Pending badge.
- **Backlog / Unscheduled — Violet (`#8b5cf6` / `#a78bfa`)**: Global Backlog section header, count pill, and backlog card accent.
- **Error / Destructive — Rose (`#f43f5e` / `#ef4444`)**: Inline validation alerts and danger glass panels (`rgba(69, 10, 10, 0.5)` fill with `rgba(239, 68, 68, 0.25)` border).

```yaml
colors:
  canvas: "#020617"
  surface: "#0f172a"
  surface-container: "#1e293b"
  surface-elevated: "#334155"
  primary: "#4f46e5"
  on-primary: "#ffffff"
  indigo-bright: "#6366f1"
  sky: "#0ea5e9"
  sky-light: "#38bdf8"
  sky-cta: "#0284c7"
  emerald: "#10b981"
  emerald-light: "#34d399"
  amber: "#f59e0b"
  amber-light: "#fbbf24"
  violet: "#8b5cf6"
  violet-light: "#a78bfa"
  rose: "#f43f5e"
  rose-red: "#ef4444"
  on-surface: "#f8fafc"
  on-surface-variant: "#cbd5e1"
  muted: "#94a3b8"
  outline: "#64748b"
```

## 3. Typography Rules

- **Inter** (or Roboto on native Android): Primary UI typeface across all headings, task cards, and controls.
  - Display / Screen Title: `24sp–28sp`, weight `800`, tight tracking (`-0.02em`).
  - Section / Row Header: `14sp–16sp`, weight `700`, tight tracking (`-0.01em`).
  - Task Title / Body: `14sp–15sp`, weight `500`–`600`, comfortable line height (`20sp–22sp`).
  - Labels & Chips: `12sp` minimum floor, weight `500`–`600`.
- **Monospace (`JetBrains Mono` / `Roboto Mono`)**: Numeric count pills (`3`, `5`), priority rank badges (`#1`), and completion timestamps (`10:42 AM`), weight `600`, `12sp`.

```yaml
typography:
  display-lg:
    fontFamily: "Inter"
    fontSize: 28px
    fontWeight: 800
    lineHeight: 34px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: "Inter"
    fontSize: 24px
    fontWeight: 800
    lineHeight: 30px
    letterSpacing: -0.02em
  title-md:
    fontFamily: "Inter"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 22px
    letterSpacing: -0.01em
  title-sm:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: -0.01em
  body-md:
    fontFamily: "Inter"
    fontSize: 15px
    fontWeight: 500
    lineHeight: 22px
  body-sm:
    fontFamily: "Inter"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
  label-md:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
  label-sm:
    fontFamily: "Inter"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 14px
  mono-sm:
    fontFamily: "JetBrains Mono"
    fontSize: 12px
    fontWeight: 600
    lineHeight: 16px
```

## 4. Component Stylings

- **Execution Section Containers**: `16dp` (`rounded-2xl`) radius, `#0f172a` at `60%` opacity with `#1e293b` `1dp` border. Collapsible header with chevron, `28dp` tinted icon badge, section title, and monospace count pill.
- **Task Cards**: `12dp` (`rounded-xl`) radius, `#0f172a` at `80%` opacity, `1dp` `#1e293b` border (amber-tinted when blocked), `14dp` internal padding. Shows completion checkbox, priority rank, task title, subtask progress chip (e.g., `2/4`), and quick action menu. Completed tasks dim to `70%` opacity with emerald check.
- **Status Pills**: Full pill (`9999dp` radius), `10%` semantic color fill, `20%` border, `12sp` text paired with a `14dp` leading icon (`Checked In at 9:05 AM`, `Day in Progress`, `Check-in Pending`).
- **Buttons**:
  - Primary: Solid Brand Indigo (`#4f46e5`), white semibold text, `10dp–12dp` radius, `48dp` minimum height on Android.
  - Secondary: `#1e293b` fill, `#334155` `1dp` border, `#e2e8f0` text.
- **Inputs & Bottom Sheets**: Inset `#020617` (`80%` opacity) fields with `#1e293b` border turning `#6366f1` on focus; modal bottom sheets use `#0f172a` with top drag handle and `24dp` top corners.
- **Android Bottom Navigation Bar**: Anchored `#0f172a` translucent bar with `1dp` top border (`#1e293b`), indigo active pill indicator, and 4 destinations: **Board**, **Backlog**, **Calendar**, **Reports**.
- **Voice-to-Text Input Button (`VoiceMicIconButton`)** *(synced from Stitch `PLAN-017`)*: `48dp × 48dp` minimum touch target, `12dp` (`rounded-md`) shape, `Icons.Rounded.Mic` in `SkyLight` (`#38bdf8`) resting tint with `Sky` `10%` press/ripple background and `IndigoBright` focus ring (`Disabled` uses `MutedSlate` at `45%` alpha). Used on:
  - **Today Quick-Add & Backlog Add dialogs**: trailing icon button inside the single-line task title `OutlinedTextField` (`"Dictate task title"`).
  - **Task Detail Sheet (Notes)**: in the header row beside **Edit / Preview**, hidden in Preview mode and when read-only (`"Dictate task notes"`).
  - **Morning Check-In (Morning Focus Note)**: in the header row beside `"Morning Focus Note (Optional)"` above the multi-line input (`"Dictate morning focus note"`).
  - **Evening Check-Out (Daily Reflection)**: in the header row beside `"Daily Reflection"` above the multi-line input (`"Dictate daily reflection"`).
  - **Unavailable Fallback**: When no speech recognizer handles `RecognizerIntent.ACTION_RECOGNIZE_SPEECH`, show a non-blocking snackbar/toast (`mic_off` icon tinted `AmberLight`, message `"Voice input isn't available on this device."`, dismiss action `"OK"`).

## 5. Layout Principles

- **Baseline & Spacing**: `4dp` / `8dp` grid with `16dp` horizontal screen padding, `12dp` gap between section cards, `8dp` gap between task cards.
- **Android Mobile Ergonomics**: Edge-to-edge portrait layout (`412×915`), `48dp × 48dp` minimum touch targets, thumb-zone bottom navigation + Floating Action Button (FAB) for quick task creation, bottom sheets for task editing/blocking/rescheduling, and full-screen stepped flows for Morning Check-In and Evening Check-Out wizards.

```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  base: 16px
  lg: 20px
  xl: 24px
  2xl: 32px
```

```yaml
rounded:
  sm: 8px
  DEFAULT: 12px
  md: 12px
  lg: 16px
  xl: 24px
  full: 9999px
```

## 6. Stitch Component References

Component implementations live in the Stitch project under `components/`:
- **Button** → `components/button.html` — `button-primary`, `button-icon`, `button-with-icon`
- **Card** → `components/card.html` — `card-elevated`, `card-action`, `card-interactive`, `card-interactive-2`
- **Chip** → `components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **Input Field** → `components/input-field.html` — `input-field-text`, `input-field-icon`
- **Tabs** → `components/tabs.html` — `tabs-horizontal`, `tabs-with-icon`
