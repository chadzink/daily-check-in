# DailyCheckIn Android App

Native Android application for **DailyCheckIn** built with **Kotlin**, **Jetpack Compose**, and **Material 3**, connecting directly to the Go Echo `/api/*` backend and Firebase Authentication.

- **Design System & Stitch Canvas:** [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) ([Stitch Project `9973880088831671636`](https://stitch.google.com/projects/9973880088831671636))
- **Implementation Plan:** [`plans/PLAN-016-android-mobile-app.md`](../plans/PLAN-016-android-mobile-app.md)
- **CI Workflow:** [`.github/workflows/android-ci.yml`](../.github/workflows/android-ci.yml)

---

## Tech Stack

- **Language & Build:** Kotlin 2.0.21, Gradle 8.11.1 Kotlin DSL, Version Catalog (`gradle/libs.versions.toml`), `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`
- **UI & Navigation:** Jetpack Compose, Material 3, Navigation Compose (4-tab bottom navigation: **Board**, **Backlog**, **Calendar**, **Reports** + full-screen **Morning Check-In** / **Evening Check-Out** wizards + **Task Detail & Subtasks** modal bottom sheet)
- **DI & State:** Hilt, MVVM with Coroutines & `StateFlow`, DataStore Preferences
- **Networking & Auth:** Retrofit, OkHttp (`AuthInterceptor` injecting Firebase Bearer JWTs), `kotlinx.serialization`, Firebase Auth Android SDK

---

## Prerequisites

- **Android Studio** (includes Android SDK API 35, Build-Tools, `adb`, and AVD Manager)
- **JDK 17–21** (`JAVA_HOME` — note that Gradle 8.11.1 requires JDK 17–23; on macOS with Homebrew/Oracle JDK 21: `/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home`)
- **ARM64-v8a Android Emulator** (recommended on Apple Silicon macOS) or a physical Android device with **USB Debugging** enabled

---

## Build Types

| Build Type | Backend API | Firebase Auth | Demo Button | Use Case |
| :--- | :--- | :--- | :---: | :--- |
| **`debug`** | `http://10.0.2.2:8080/api/` (overridable) | Local Auth Emulator (`10.0.2.2:9099`) | Shown | Local Android Emulator & USB dev |
| **`prodDebug`** | `https://api.example.com/api/` (overridable) | Live Firebase Auth | Hidden | Personal phone testing & sideloading (auto-signed with debug key) |
| **`release`** | `https://api.example.com/api/` (overridable) | Live Firebase Auth | Hidden | Minified production builds |

---

## Configuration & Secrets Hygiene

Copy the keys from [`local.properties.example`](./local.properties.example) into `android/local.properties` (which is gitignored):

```properties
sdk.dir=/Users/<your-username>/Library/Android/sdk
DAILYCHECKIN_PROD_API_URL=https://api.example.com/api/
FIREBASE_PROJECT_ID=your-firebase-project-id
FIREBASE_API_KEY=your-android-firebase-api-key
FIREBASE_APP_ID=1:000000000000:android:your-app-id
```

> **Never commit** `android/local.properties`, production `google-services.json`, or release `.jks` / `.keystore` files. All are excluded in the repository `.gitignore`.

---

## Running Locally

### 1. Android Emulator (Against Local Docker Emulators & Go Server)

Start the local stack from the repo root:
```bash
docker compose up -d
make seed-demo-user
export FIRESTORE_EMULATOR_HOST="localhost:8085"
export FIREBASE_AUTH_EMULATOR_HOST="localhost:9099"
go run ./cmd/server
```

Then open `android/` in Android Studio and click **Run** (`debug` variant), or install via CLI:
```bash
JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  ./gradlew installDebug
```
Tap **Use Demo Account → Sign In** (`demo@dailycheckin.com` / `Password123!`).

### 2. Physical Android Phone (Against Local Mac Backend via USB)

`10.0.2.2` only resolves inside the Android Emulator. For a USB-connected phone, tunnel `localhost` with `adb reverse`:
```bash
~/Library/Android/sdk/platform-tools/adb reverse tcp:8080 tcp:8080
~/Library/Android/sdk/platform-tools/adb reverse tcp:9099 tcp:9099

JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  ./gradlew installDebug \
  -PDAILYCHECKIN_DEBUG_API_URL="http://localhost:8080/api/" \
  -PFIREBASE_AUTH_EMULATOR_HOST_ANDROID="localhost"
```

### 3. Personal Phone (Against Live Production / Cloud Run)

With your production Firebase values set in `android/local.properties`:
```bash
# Install directly over USB:
JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  ./gradlew installProdDebug

# Or build a sideloadable APK at app/build/outputs/apk/prodDebug/app-prodDebug.apk:
JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  ./gradlew assembleProdDebug
```

---

## Testing & Verification

```bash
# Run JVM unit tests, debug APK assembly, and Android lint
JAVA_HOME=/Library/Java/JavaVirtualMachines/openjdk-21.jdk/Contents/Home \
  ./gradlew testDebugUnitTest assembleDebug lintDebug
```

Unit tests cover ViewModels (`LoginViewModelTest`, `TodayBoardViewModelTest`, `BacklogViewModelTest`, `MorningCheckInViewModelTest`, `EveningCheckOutViewModelTest`), backend JSON DTO compatibility (`BoardDtosSerializationTest`), and Markdown/CSV export formatting (`ExportFormattersTest`).

---

## Optional: Stitch Design Sync Setup

You do **not** need Google Stitch access to build, test, or run the Android app. [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) is the self-contained local design system reference used by the Compose theme.

If you want to iterate on mobile UI designs in Stitch on a clone or fork:

1. Install and enable the **Stitch Design** plugin in Antigravity and sign in with your own Google/Stitch account (no Stitch credentials or MCP configs are stored in this repository).
2. Create your own Stitch project (or request access to the canonical project) and update `stitch_project_id` and `stitch_canvas_url` in [`docs/MOBILE_DESIGN.md`](../docs/MOBILE_DESIGN.md) if working on a fork.
3. Run the `mobile-stitch-sync` skill ([`.agents/skills/mobile-stitch-sync/SKILL.md`](../.agents/skills/mobile-stitch-sync/SKILL.md)) to pull approved screen updates into `docs/MOBILE_DESIGN.md` and `android/`.

> **Security:** Keep Stitch authentication and API keys strictly in your local IDE/plugin configuration — never commit them to git.
