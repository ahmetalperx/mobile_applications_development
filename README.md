<div align="center">

# 📱 Mobile Applications Development (`DR2-06`)

**Kotlin, Jetpack Compose, Coroutines, Firebase Cloud Firestore, Sensors & MVVM Laboratory Portfolio - FERIT Osijek**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Coroutines](https://img.shields.io/badge/Coroutines-1.10.1-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/coroutines-overview.html)
[![Firebase Firestore](https://img.shields.io/badge/Firebase-Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/docs/firestore)
[![Navigation Compose](https://img.shields.io/badge/Navigation-2.8.5-0F9D58?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/develop/ui/compose/navigation)
[![Android Studio](https://img.shields.io/badge/Android%20API-24--35-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![FERIT Osijek](https://img.shields.io/badge/FERIT-Osijek-005A9C?style=for-the-badge)](https://www.ferit.unios.hr/)

*Incremental Android laboratory exercises (`lab-01` through `lab-05`) built with Jetpack Compose and Material 3 for the **Mobile Applications Development** course (`DR2-06`) at FERIT Osijek, progressing from a static BMI starter template (`Predlozak_1`) to a full two-screen **MVVM** application with Cloud Firestore persistence, accelerometer step detection, and local notifications.*

[Overview](#-overview) · [Labs Breakdown](#-laboratory-exercises-lab-01--lab-05) · [Architecture](#-mvvm-architecture-lab-05) · [Firestore Schema](#-firebase-firestore-schema) · [Structure](#-repository-structure) · [How to Run](#-how-to-run)

</div>

---

## 📌 Overview

This repository stores each laboratory stage separately so the progression from a single-screen static Composable to a reactive, multi-screen MVVM architecture can be inspected and run independently.

<div align="center">
  <img src="./docs/lab-progression.svg" alt="Laboratory Progression Overview" width="100%">
</div>

| Lab | Topic | Core Features Implemented | Key Files |
| :---: | :--- | :--- | :--- |
| [**`lab-01`**](./lab-01) | **Starter Template (`Predlozak_1`)** | Hard-coded BMI preview card (`191 cm`, `100 kg`), profile avatar, background watermark, localized `strings.xml` (`en`, `hr`, `de`) | [`MainActivity.kt`](./lab-01/app/src/main/java/com/example/predlozak_1/MainActivity.kt) |
| [**`lab-02`**](./lab-02) | **Kotlin Coroutines** | `rememberCoroutineScope()`, non-blocking `delay()`, `CircularProgressIndicator`, weight `TextField` with `toFloatOrNull()` validation, ideal BMI (`21.7`) `LinearProgressIndicator` | [`MainActivity.kt`](./lab-02/app/src/main/java/com/example/predlozak_1/MainActivity.kt) |
| [**`lab-03`**](./lab-03) | **Firebase Cloud Firestore** | `LaunchedEffect(Unit)` async load via `.await()`, height `TextField` (`newHeightInput`), `Save` action persisting `{heightCm, weightKg, bmi}` to `bmidata/main` | [`MainActivity.kt`](./lab-03/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`google-services.json.example`](./lab-03/app/google-services.json.example) |
| [**`lab-04`**](./lab-04) | **Sensors & Notifications** | `NavHost` (`main_screen` <-> `step_screen`), `ACTIVITY_RECOGNITION` & `POST_NOTIFICATIONS`, `Sensor.TYPE_ACCELEROMETER` step counting (`sqrt(x²+y²+z²) > 12f`), notification + `"Steps"` Firestore log every 50 steps | [`MainActivity.kt`](./lab-04/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`AndroidManifest.xml`](./lab-04/app/src/main/AndroidManifest.xml) |
| [**`lab-05`**](./lab-05) | **MVVM Architecture** | Clean `model/`, `view/`, `viewmodel/`, `util/` separation, `MainViewModel` & `StepViewModel` with `StateFlow`/`SharedFlow`, min/max weight analytics (`BMI` collection), clean `MainActivity` host | [`MainActivity.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`MainViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/MainViewModel.kt) · [`StepViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/StepViewModel.kt) |

---

## 🧪 Laboratory Exercises (`lab-01` – `lab-05`)

### 🔹 `lab-01` — Starter UI (`Predlozak_1`)
Base starter project provided for the course (`com.example.predlozak_1`):
- Renders `UserPreview(191, 100)` with a transparent gym background (`R.drawable.fitness`), circular avatar (`R.drawable.profile_pic`), `"Hello Miljenko"` header, and calculated BMI status (`"BMI too low"`, `"Ideal BMI"`, `"BMI to high"`).
- Includes multi-language string resources (`values`, `values-hr-rHR`, `values-de-rDE`).

### 🔹 `lab-02` — Kotlin Coroutines & BMI Progress
Extends `Predlozak_1` with asynchronous UI updates and input validation:
- **Ideal BMI Difference:** Uses `rememberCoroutineScope()` and non-blocking `delay()` alongside `CircularProgressIndicator` to compute `abs(bmi - 21.7f)`.
- **Independent Assignment:** Adds a decimal `TextField` for new weight input (`toFloatOrNull()` validation with error state), simulates calculation via `delay(1000)`, computes relative progress toward `21.7`, and reveals `LinearProgressIndicator` (`0f..1f`) with `"New BMI: X.X - Progress: YY%"` only after calculation completes.

### 🔹 `lab-03` — Firebase Cloud Firestore Integration
Replaces static `191, 100` arguments with live cloud persistence:
- **Firestore Async Read:** Removes hard-coded parameters from `UserPreview()` and fetches `bmidata/main` on launch inside `LaunchedEffect(Unit)` using `kotlinx-coroutines-play-services` (`.await()`).
- **Assignment 1 (Height Input):** Adds `newHeightInput` numeric `TextField` alongside weight input.
- **Assignment 2 (`Save` Action):** Validates height and weight, recalculates BMI, writes `heightCm`, `weightKg`, and `bmi` to `bmidata/main` via `.set(hashMapOf(...)).await()`, and updates UI state reactively.

### 🔹 `lab-04` — Sensors, Notifications & Multi-Screen Navigation
Introduces a second screen powered by device motion sensors and local notifications:
- **Navigation Compose:** Sets up `NavHost` with `"main_screen"` and `"step_screen"`.
- **Runtime Permissions:** Declares `ACTIVITY_RECOGNITION` and `POST_NOTIFICATIONS` in `AndroidManifest.xml` and requests them on startup in `MainActivity.requestPermission()`.
- **Accelerometer Step Detector:** Registers `Sensor.TYPE_ACCELEROMETER` inside `DisposableEffect(Unit)` (unregistering in `onDispose`) and detects steps from acceleration magnitude `sqrt(x² + y² + z²) > 12f` with peak-reset & cooldown debouncing.
- **Milestones (`50, 100, 150...`):** Every 50 detected steps, triggers a local notification via `NotificationChannel` + `NotificationCompat.Builder` and stores `{steps, timestamp: FieldValue.serverTimestamp()}` in Firestore's `"Steps"` collection exactly once per milestone.

### 🔹 `lab-05` — Full MVVM Architecture
Refactors both `MainScreen` and `StepCounterScreen` into decoupled layers:
- **`model/UserData.kt`:** Data classes `UserData` and `StepRecord`.
- **`viewmodel/MainViewModel.kt`:** Holds `StateFlow` UI state (`heightCm`, `weightKg`, `status`, `bmiText`, `analysisResult`, `progressValue`, `progressLabel`), loads `bmidata/main`, saves entries to both `BMI` (history) and `bmidata/main`, and computes min/max weight & BMI analytics (`fetchExtremes`).
- **`viewmodel/StepViewModel.kt`:** Processes accelerometer magnitude readings, increments `stepCount`, writes every 50-step milestone to `"Steps"` in Firestore, and emits a one-shot `SharedFlow<Int>` notification trigger.
- **`util/NotificationHelper.kt`:** Encapsulates notification channel creation and `POST_NOTIFICATIONS` permission checks.
- **`MainActivity.kt`:** Contains only permission setup and `NavHost`.

---

## 🏗️ MVVM Architecture (`lab-05`)

<div align="center">
  <img src="./docs/mvvm-architecture.svg" alt="Lab 05 MVVM Architecture Diagram" width="100%">
</div>

---

## 🗄️ Firebase Firestore Schema

Labs 3, 4, and 5 expect the following Cloud Firestore collections (start in test mode during lab development):

| Collection | Document | Fields | Used In |
| :--- | :--- | :--- | :--- |
| `bmidata` | `main` | `heightCm` (int), `weightKg` (int), `bmi` (double) | `lab-03`, `lab-04`, `lab-05` |
| `BMI` | Auto-ID | `Height` (int), `Weight` (float), `timestamp` (ServerTimestamp) | `lab-05` (`Save` + `Analyze data`) |
| `Steps` | Auto-ID | `steps` (int), `timestamp` (ServerTimestamp) | `lab-04`, `lab-05` (every 50 steps) |

---

## 📁 Repository Structure

```text
mobile_applications_development/
├── docs/
│   ├── lab-progression.svg
│   └── mvvm-architecture.svg
├── lab-01/                        # Starter project (Predlozak_1 static BMI card)
├── lab-02/                        # Coroutines + BMI progress bar
├── lab-03/                        # Firebase Firestore read/write (bmidata/main)
├── lab-04/                        # NavHost + TYPE_ACCELEROMETER + Notifications + Steps DB
├── lab-05/                        # Full MVVM refactor (model / view / viewmodel / util)
│   └── app/src/main/java/com/example/predlozak_1/
│       ├── MainActivity.kt
│       ├── model/UserData.kt
│       ├── util/NotificationHelper.kt
│       ├── view/
│       │   ├── MainScreen.kt
│       │   └── StepCounterScreen.kt
│       └── viewmodel/
│           ├── MainViewModel.kt
│           └── StepViewModel.kt
├── .gitignore
└── README.md
```

---

## ⚙️ Tech Stack

| Component | Version / Library |
| :--- | :--- |
| **Language** | Kotlin `2.2.10` (JVM Target `11`) |
| **Build System** | Android Gradle Plugin `9.2.1`, Gradle `9.4.1` (`libs.versions.toml`) |
| **UI Toolkit** | Jetpack Compose BOM `2024.09.00` + Material 3 |
| **Async / Lifecycle** | `kotlinx-coroutines-android:1.10.1`, `lifecycle-viewmodel-compose:2.8.7` |
| **Backend** | Firebase BOM `33.7.0` (`firebase-firestore`, `firebase-auth`, `kotlinx-coroutines-play-services`) |
| **Navigation** | `androidx.navigation:navigation-compose:2.8.5` |
| **SDK Targets** | `minSdk = 24`, `compileSdk = 35`, `targetSdk = 35` |

---

## ▶️ How to Run

1. Open **Android Studio** and select **Open** -> choose any standalone lab directory (`lab-01` through `lab-05`).
2. **Drawable & Wrapper Resources Note:** To keep the repository clean and text-native, drawable placeholders (`fitness.xml` and `profile_pic.xml` VectorDrawables) are provided directly in `res/drawable/`.
   - If you prefer the course raster drawables (`fitness.jpg` / `profile_pic.png`), remove `fitness.xml` and `profile_pic.xml` before adding your `.jpg`/`.png` files so AAPT does not report duplicate resources.
   - Let Android Studio sync Gradle automatically (`Gradle 9.4.1` via `gradle-wrapper.properties`), or copy your local `gradle/wrapper/gradle-wrapper.jar` if building from CLI.
3. **Firebase Setup (required for `lab-03`, `lab-04`, `lab-05`):**
   - Create a project in [Firebase Console](https://console.firebase.google.com) and enable **Cloud Firestore** (test mode).
   - Optionally add `bmidata/main` with `heightCm: 191`, `weightKg: 100`, `bmi: 27.4`.
   - In Android Studio, connect via **Tools -> Firebase -> Cloud Firestore -> Connect to Firebase** (this generates `app/google-services.json`, matching [`google-services.json.example`](./lab-05/app/google-services.json.example)).
4. Run on an Android device or emulator (`Shift + F10`). On `lab-04` and `lab-05`, allow **Physical Activity** and **Notifications** permissions when prompted.
