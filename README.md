<div align="center">

# 📱 Mobile Applications Development (`DR2-06`)

**Kotlin, Jetpack Compose, Coroutines, Firebase Cloud Firestore, Motion Sensors & MVVM Laboratory Portfolio - FERIT Osijek**

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Coroutines](https://img.shields.io/badge/Coroutines-1.10.1-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/coroutines-overview.html)
[![Firebase Firestore](https://img.shields.io/badge/Firebase-Firestore-FFCA28?style=for-the-badge&logo=firebase&logoColor=black)](https://firebase.google.com/docs/firestore)
[![Navigation Compose](https://img.shields.io/badge/Navigation-2.8.5-0F9D58?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/develop/ui/compose/navigation)
[![Android Studio](https://img.shields.io/badge/Android%20API-24--35-3DDC84?style=for-the-badge&logo=androidstudio&logoColor=white)](https://developer.android.com/studio)
[![FERIT Osijek](https://img.shields.io/badge/FERIT-Osijek-005A9C?style=for-the-badge)](https://www.ferit.unios.hr/)

*Incremental Android laboratory portfolio (`lab-01` through `lab-05`) completed for the **Mobile Applications Development** (`DR2-06`) course at **FERIT (Faculty of Electrical Engineering, Computer Science and Information Technology Osijek)**. Starting from the single-screen `Predlozak_1` BMI template, each lab layers asynchronous Kotlin Coroutines, Cloud Firestore persistence, hardware accelerometer step detection, local system notifications, and a clean reactive **MVVM** architecture.*

[Overview](#-overview) · [UI Previews](#-screen-previews-svg-wireframes) · [Lab-by-Lab Deep Dive](#-laboratory-exercises-lab-01--lab-05) · [Architecture](#-mvvm-architecture--data-flow-lab-05) · [Firestore Schema](#-firebase-cloud-firestore-schema) · [Permissions & Dependencies](#-permissions--dependencies) · [Local Assets Guide (PC)](#-adding-original-raster-assets--wrapper-from-your-pc) · [How to Run](#️-how-to-run-in-android-studio)

</div>

---

## 📌 Overview

Rather than overwriting one codebase across sessions, each laboratory stage is preserved as an independent, self-contained Gradle Android project (`lab-01/` through `lab-05/`). Every subsequent lab builds cleanly upon the previous stage while satisfying both the guided **Lab Work** and every **Independent Assignment** from the course sheets.

<div align="center">
  <img src="./docs/lab-progression.svg" alt="Laboratory Progression Overview" width="100%">
</div>

| Lab | Topic | Key Technologies & Implemented Requirements | Source Entrypoints |
| :---: | :--- | :--- | :--- |
| [**`lab-01`**](./lab-01) | **Starter UI (`Predlozak_1`)** | Static `UserPreview(191, 100)`, BMI status logic, transparent fitness backdrop (`alpha = 0.1f`), circular avatar, `en` / `hr` / `de` `strings.xml` | [`MainActivity.kt`](./lab-01/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`build.gradle.kts`](./lab-01/app/build.gradle.kts) |
| [**`lab-02`**](./lab-02) | **Kotlin Coroutines** | `rememberCoroutineScope()`, non-blocking `delay()`, `CircularProgressIndicator`, weight `TextField` (`toFloatOrNull()` validation), ideal BMI (`21.7`) `LinearProgressIndicator` | [`MainActivity.kt`](./lab-02/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`libs.versions.toml`](./lab-02/gradle/libs.versions.toml) |
| [**`lab-03`**](./lab-03) | **Firebase Cloud Firestore** | Removes hard-coded values, `LaunchedEffect(Unit)` + `.await()` reading `bmidata/main`, height `TextField` (`newHeightInput`), `Save` button persisting `{heightCm, weightKg, bmi}` | [`MainActivity.kt`](./lab-03/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`google-services.json.example`](./lab-03/app/google-services.json.example) |
| [**`lab-04`**](./lab-04) | **Sensors & Notifications** | `NavHost` (`main_screen` <-> `step_screen`), `ACTIVITY_RECOGNITION` & `POST_NOTIFICATIONS`, `TYPE_ACCELEROMETER` in `DisposableEffect`, `NotificationCompat` + `"Steps"` DB write every 50 steps | [`MainActivity.kt`](./lab-04/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`AndroidManifest.xml`](./lab-04/app/src/main/AndroidManifest.xml) |
| [**`lab-05`**](./lab-05) | **MVVM Architecture** | Clean `model/`, `view/`, `viewmodel/`, `util/` layers; `MainViewModel` + `StepViewModel` with `StateFlow` / `SharedFlow`; `"BMI"` min/max analytics (`fetchExtremes`); slim `NavHost` host | [`MainActivity.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/MainActivity.kt) · [`MainViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/MainViewModel.kt) · [`StepViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/StepViewModel.kt) |

---

## 📱 Screen Previews (SVG Wireframes)

Because binary raster assets are replaced with vector drawables in GitHub text storage, the vector mockups below illustrate the rendered layout, interactive states, notification banner, and progress indicators across all five labs:

<table>
  <tr>
    <td align="center" width="25%"><b>1. Starter Card (<code>lab-01</code>)</b></td>
    <td align="center" width="25%"><b>2. Coroutines &amp; Firestore (<code>lab-02</code>/<code>03</code>)</b></td>
    <td align="center" width="25%"><b>3. Step Sensor &amp; Alert (<code>lab-04</code>)</b></td>
    <td align="center" width="25%"><b>4. MVVM &amp; Analytics (<code>lab-05</code>)</b></td>
  </tr>
  <tr>
    <td align="center"><img src="./docs/preview-lab-01.svg" alt="Lab 01 Starter Screen Wireframe" width="100%" /></td>
    <td align="center"><img src="./docs/preview-lab-02-03.svg" alt="Lab 02 and Lab 03 BMI and Firestore Wireframe" width="100%" /></td>
    <td align="center"><img src="./docs/preview-lab-04.svg" alt="Lab 04 Accelerometer Step Counter Wireframe" width="100%" /></td>
    <td align="center"><img src="./docs/preview-lab-05.svg" alt="Lab 05 MVVM MainScreen Analytics Wireframe" width="100%" /></td>
  </tr>
</table>

---

## 🧪 Laboratory Exercises (`lab-01` – `lab-05`)

### 🔹 `lab-01` — Starter UI (`Predlozak_1`)
Establishes the baseline Jetpack Compose Material 3 project (`com.example.predlozak_1`, `compileSdk = 35`, `minSdk = 24`):
- **BMI Computation:** `UserPreview(191, 100)` computes $\text{BMI} = \frac{\text{weightKg}}{(\text{heightCm}/100)^2} \approx 27.4$ and maps it to status text (`"BMI too low"` for `< 18.5`, `"Ideal BMI"` for `18.5..24.9`, `"BMI to high"` otherwise).
- **Composable Layout:** Layered `Box` combining a low-opacity full-bleed gym background (`R.drawable.fitness`, `alpha = 0.1f`) with a `Row` containing a circular `64.dp` avatar (`R.drawable.profile_pic`, `CircleShape`) and greeting typography (`"Hello Miljenko"`).
- **Localization Support:** Pre-configured resource directories in [`values/strings.xml`](./lab-01/app/src/main/res/values/strings.xml), [`values-hr-rHR/strings.xml`](./lab-01/app/src/main/res/values-hr-rHR/strings.xml), and [`values-de-rDE/strings.xml`](./lab-01/app/src/main/res/values-de-rDE/strings.xml).

---

### 🔹 `lab-02` — Kotlin Coroutines & Ideal BMI Progress
Replaces blocking thread behavior with structured Jetpack Compose concurrency (`kotlinx-coroutines-android:1.10.1`, `lifecycle-runtime-compose:2.8.7`):
- **Non-Blocking Ideal Distance (`Calculate difference from ideal BMI`):** Launches in `rememberCoroutineScope()`, sets `isLoading = true` to display `CircularProgressIndicator`, awaits `delay(1500)`, and computes $|\text{BMI} - 21.7|$ formatted with `Locale.US`.
- **Independent Assignment — Target BMI Progress:**
  - Adds a decimal `TextField` (`KeyboardType.Decimal`) accepting weight in kilograms, normalizing commas/dots (`replace(',', '.')`) and validating via `.toFloatOrNull()`. Invalid or non-positive input renders a Material error message without launching a coroutine.
  - Clicking **Calculate Progress Towards Ideal BMI** simulates async work (`delay(1000)`), calculates $\text{BMI}_{\text{new}}$, and normalizes progress towards the ideal target (`21.7f`):
    - $\text{BMI}_{\text{new}} > \text{BMI}_{\text{initial}} \implies \text{progress} = 0\text{f}\ (0\%)$
    - $\text{BMI}_{\text{new}} \le 21.7 \implies \text{progress} = 1\text{f}\ (100\%)$
    - Otherwise $\text{progress} = \operatorname{coerceIn}\!\left(\frac{\text{BMI}_{\text{initial}} - \text{BMI}_{\text{new}}}{\text{BMI}_{\text{initial}} - 21.7},\ 0\text{f},\ 1\text{f}\right)$
  - Renders `LinearProgressIndicator(progress = { progressValue })` and `"New BMI: X.X - Progress: YY%"` **only after** calculation succeeds (`hasProgressResult == true`).

---

### 🔹 `lab-03` — Firebase Cloud Firestore Integration
Connects the application to a remote NoSQL backend (`firebase-bom:33.7.0`, `firebase-firestore`, `kotlinx-coroutines-play-services:1.10.1`):
- **Asynchronous Launch Load:** Removes fixed `(191, 100)` parameters from `UserPreview()`. Reactive states (`heightCm`, `weightKg`) start at `0` (guarded by `if (heightMeters > 0f)` against division by zero) and populate once inside `LaunchedEffect(Unit)` via:
  ```kotlin
  val document = FirebaseFirestore.getInstance()
      .collection("bmidata").document("main").get().await()
  ```
- **Independent Assignment 1 (`newHeightInput`):** Adds a numeric `TextField` for centimeter height inside the same form `Column`.
- **Independent Assignment 2 (`Save` Button):** Validates both height (`toIntOrNull()`) and weight (`toFloatOrNull()`), calculates `newBmi`, writes `hashMapOf("heightCm" to ..., "weightKg" to ..., "bmi" to ...)` via `.set(data).await()`, and immediately updates reactive UI state with status feedback.

---

### 🔹 `lab-04` — Motion Sensors, Local Notifications & Multi-Screen Navigation
Expands the single screen into a multi-destination app (`navigation-compose:2.8.5`, `ACTIVITY_RECOGNITION`, `POST_NOTIFICATIONS`):
- **Navigation Host:** Configures `NavHost` with `"main_screen"` (`MainScreen`) and `"step_screen"` (`StepScreen`), connected by `"Go to step counter"` and `"Go to main screen"` buttons.
- **Runtime Permissions:** Declares permissions in [`AndroidManifest.xml`](./lab-04/app/src/main/AndroidManifest.xml) and prompts missing permissions (`ACTIVITY_RECOGNITION` on API 29+, `POST_NOTIFICATIONS` on API 33+) on startup via `requestPermission()`.
- **Accelerometer Step Detection (`Sensor.TYPE_ACCELEROMETER`):**
  - Registers `SensorEventListener` inside `DisposableEffect(Unit)` with `SensorManager.SENSOR_DELAY_UI` and automatically calls `unregisterListener` inside `onDispose` so battery/CPU usage stops when navigating away.
  - Computes 3-axis acceleration vector magnitude:
    $$|\vec{a}| = \sqrt{x^2 + y^2 + z^2}$$
  - Uses peak threshold `magnitude > 12f` combined with hysteresis recovery (`magnitude < 10.8f`) and a `300 ms` refractory debounce so each physical step/shake increments `stepCount` cleanly (`"Steps: $stepCount"`).
- **Milestone Notifications & Firestore Logging:** Tracks `lastSavedMilestone` (`0, 50, 100, 150...`). Each time `stepCount >= lastSavedMilestone + 50`, it updates the milestone **before** firing async writes (preventing duplicate records), builds a notification on channel `"steps_channel"` via `NotificationCompat.Builder`, and writes `{steps, timestamp: FieldValue.serverTimestamp()}` to Firestore's `"Steps"` collection.

---

### 🔹 `lab-05` — Full MVVM Architecture Refactor
Separates UI rendering, state ownership, notification plumbing, and Firestore logic across clean packages (`lifecycle-viewmodel-compose:2.8.7`, `firebase-auth`):

| Package / File | Role | Responsibilities |
| :--- | :--- | :--- |
| [`model/UserData.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/model/UserData.kt) | **Model** | Pure data classes `UserData(height, weight)` and `StepRecord(steps)` |
| [`viewmodel/MainViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/MainViewModel.kt) | **ViewModel** | Exposes `StateFlow` UI states (`heightCm`, `weightKg`, `bmiText`, `status`, `analysisResult`, `progressValue`, `progressLabel`), loads `bmidata/main`, dual-writes saves to `BMI` history + `bmidata/main`, and implements `fetchExtremes()` min/max BMI analytics |
| [`viewmodel/StepViewModel.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/viewmodel/StepViewModel.kt) | **ViewModel** | Holds `stepCount` & `lastSavedMilestone` `StateFlow`s, filters accelerometer magnitudes, saves every +50 milestone to Firestore `"Steps"`, and emits one-shot `SharedFlow<Int>` `milestoneNotification` events |
| [`util/NotificationHelper.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/util/NotificationHelper.kt) | **Utility** | Encapsulates `NotificationChannel` creation (`IMPORTANCE_DEFAULT`), API 33+ permission check, and `NotificationCompat.Builder` dispatch |
| [`view/MainScreen.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/view/MainScreen.kt) | **View** | Observes `MainViewModel` via `collectAsState()`; zero business logic or direct Firestore calls |
| [`view/StepCounterScreen.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/view/StepCounterScreen.kt) | **View** | Observes `StepViewModel`, collects `milestoneNotification` inside `LaunchedEffect`, and forwards `Sensor.TYPE_ACCELEROMETER` readings from `DisposableEffect` |
| [`MainActivity.kt`](./lab-05/app/src/main/java/com/example/predlozak_1/MainActivity.kt) | **Host** | Minimal entry point containing only `requestPermission()` and `NavHost` routing (`"main_screen"` <-> `"step_counter"`) |

---

## 🏗️ MVVM Architecture & Data Flow (`lab-05`)

<div align="center">
  <img src="./docs/mvvm-architecture.svg" alt="Lab 05 MVVM Architecture Diagram" width="100%">
</div>

```mermaid
flowchart LR
    MA["MainActivity.kt<br/>Permissions + NavHost"] --> MS["view/MainScreen.kt"]
    MA --> SS["view/StepCounterScreen.kt"]
    MS <-->|"Events / collectAsState()"| MVM["viewmodel/MainViewModel.kt<br/>StateFlow + Coroutines"]
    SS <-->|"Sensor magnitude / SharedFlow"| SVM["viewmodel/StepViewModel.kt<br/>50-Step Milestone Logic"]
    SS -->|"One-shot event"| NH["util/NotificationHelper.kt<br/>NotificationCompat"]
    MVM -->|"Read / Dual-Write"| FS[("Firebase Cloud Firestore<br/>bmidata/main · BMI")]
    SVM -->|"Write every 50 steps"| FSS[("Firebase Cloud Firestore<br/>Steps")]
    MVM --> MD["model/UserData.kt"]
```

---

## 🗄️ Firebase Cloud Firestore Schema

Start Firestore in **Test Mode** during course testing (`allow read, write: if request.time < ...;`):

| Collection | Document ID | Fields & Types | Purpose | Used In |
| :--- | :--- | :--- | :--- | :--- |
| `bmidata` | `main` | `heightCm` (`int64`), `weightKg` (`int64`), `bmi` (`double`) | Persistent user height/weight loaded on app startup | `lab-03`, `lab-04`, `lab-05` |
| `BMI` | Auto-ID | `Height` (`int`), `Weight` (`float`), `timestamp` (`serverTimestamp`) | Historical entries queried by `Analyze data` (`fetchExtremes`) | `lab-05` |
| `Steps` | Auto-ID | `steps` (`int`), `timestamp` (`serverTimestamp`) | Step count checkpoints recorded at `50, 100, 150...` | `lab-04`, `lab-05` |

---

## 🔐 Permissions & Dependencies

| Permission / Library | Declared / Configured In | Purpose |
| :--- | :--- | :--- |
| `android.permission.ACTIVITY_RECOGNITION` | `lab-04`, `lab-05` `AndroidManifest.xml` + `MainActivity.requestPermission()` | Motion & activity sensor access (Android 10+ / API 29+) |
| `android.permission.POST_NOTIFICATIONS` | `lab-04`, `lab-05` `AndroidManifest.xml` + `MainActivity.requestPermission()` | Milestone notification display (Android 13+ / API 33+) |
| `kotlinx-coroutines-core` & `-android` (`1.10.1`) | `lab-02` – `lab-05` | Non-blocking background coroutines (`rememberCoroutineScope`, `viewModelScope`) |
| `kotlinx-coroutines-play-services` (`1.10.1`) | `lab-03` – `lab-05` | `.await()` suspension bridge for Firebase `Task<T>` |
| `firebase-bom` (`33.7.0`) + `firebase-firestore` (+ `firebase-auth`) | `lab-03` – `lab-05` | Cloud Firestore read/write persistence and BOM version alignment |
| `androidx.navigation:navigation-compose` (`2.8.5`) | `lab-04`, `lab-05` | Compose `NavHost` screen navigation |
| `androidx.lifecycle:lifecycle-viewmodel-compose` (`2.8.7`) | `lab-05` | `viewModel()` injection and `StateFlow` UI integration |

---

## 📂 Adding Original Raster Assets & Wrapper from Your PC

To keep this GitHub repository purely text-native (`VectorDrawable` XML placeholders + SVG diagrams) without committing large binaries, `fitness.jpg` (`2.6 MB`), `profile_pic.png` (`46 KB`), `mipmap-*/*.webp`, and `gradle-wrapper.jar` were omitted from GitHub. Every `lab-01` – `lab-05` folder compiles cleanly as-is using the included [`fitness.xml`](./lab-01/app/src/main/res/drawable/fitness.xml), [`profile_pic.xml`](./lab-01/app/src/main/res/drawable/profile_pic.xml), and `mipmap-mdpi/ic_launcher*.xml` resources.

If you want to restore the **exact course starter images and wrapper JAR** from your local `Predlozak_1` folder into a cloned copy of this repo on Windows:

### 1. Exact Source -> Destination Path Mapping (Repeat for `lab-01` through `lab-05`)

| What to Copy from Your `Predlozak_1` Folder | Exact Target Path Inside Each `lab-0X/` Folder | Important Note |
| :--- | :--- | :--- |
| `<Predlozak_1>\app\src\main\res\drawable\fitness.jpg` | `lab-0X\app\src\main\res\drawable\fitness.jpg` | **Delete `fitness.xml`** in that folder first (prevents AAPT duplicate resource error) |
| `<Predlozak_1>\app\src\main\res\drawable\profile_pic.png` | `lab-0X\app\src\main\res\drawable\profile_pic.png` | **Delete `profile_pic.xml`** in that folder first (prevents AAPT duplicate resource error) |
| `<Predlozak_1>\app\src\main\res\mipmap-mdpi\ic_launcher*.webp` | `lab-0X\app\src\main\res\mipmap-mdpi\` | **Delete `mipmap-mdpi\ic_launcher*.xml`** first |
| `<Predlozak_1>\app\src\main\res\mipmap-{hdpi,xhdpi,xxhdpi,xxxhdpi}\*.webp` | `lab-0X\app\src\main\res\mipmap-{hdpi,xhdpi,xxhdpi,xxxhdpi}\` | Optional high-DPI launcher icons |
| `<Predlozak_1>\gradle\wrapper\gradle-wrapper.jar` | `lab-0X\gradle\wrapper\gradle-wrapper.jar` | Only needed for CLI `./gradlew`; Android Studio downloads automatically |

### 2. One-Shot Windows PowerShell Script

Run this inside your cloned `mobile_applications_development` folder (adjust `$STARTER` to your local `Predlozak_1` path):

```powershell
$STARTER = "C:\path\to\Predlozak_1"
$REPO    = Get-Location

foreach ($lab in @("lab-01","lab-02","lab-03","lab-04","lab-05")) {
    $res = "$REPO\$lab\app\src\main\res"

    # 1. Remove text-only VectorDrawable placeholders to prevent duplicate resource errors
    Remove-Item "$res\drawable\fitness.xml", "$res\drawable\profile_pic.xml" -ErrorAction SilentlyContinue
    Remove-Item "$res\mipmap-mdpi\ic_launcher.xml", "$res\mipmap-mdpi\ic_launcher_round.xml" -ErrorAction SilentlyContinue

    # 2. Copy original raster drawables, launcher mipmaps, and Gradle wrapper JAR
    Copy-Item "$STARTER\app\src\main\res\drawable\fitness.jpg" "$res\drawable\" -Force
    Copy-Item "$STARTER\app\src\main\res\drawable\profile_pic.png" "$res\drawable\" -Force
    foreach ($dpi in @("mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi")) {
        New-Item -ItemType Directory -Force "$res\mipmap-$dpi" | Out-Null
        Copy-Item "$STARTER\app\src\main\res\mipmap-$dpi\*.webp" "$res\mipmap-$dpi\" -Force
    }
    Copy-Item "$STARTER\gradle\wrapper\gradle-wrapper.jar" "$REPO\$lab\gradle\wrapper\" -Force
}
```

---

## ▶️ How to Run in Android Studio

1. Clone this repository (`git clone https://github.com/ahmetalperx/mobile_applications_development.git`).
2. Open **Android Studio** -> **Open** -> select any standalone folder (`lab-01` through `lab-05`). Wait for Gradle `9.4.1` sync to finish.
3. **Firebase Setup (`lab-03`, `lab-04`, `lab-05` only):**
   - Create a project in [Firebase Console](https://console.firebase.google.com) -> enable **Cloud Firestore** in test mode (Frankfurt / Europe region recommended).
   - *(Optional for `lab-03` initial read)* Create collection `bmidata` -> document `main` -> add fields `heightCm: 191` (`number`), `weightKg: 100` (`number`), `bmi: 27.4` (`number`).
   - In Android Studio, open **Tools -> Firebase -> Cloud Firestore -> Connect to Firebase** so `app/google-services.json` is generated automatically (ignored by `.gitignore`; template available at [`docs/google-services.json.example`](./docs/google-services.json.example)).
4. Click **Run (`Shift + F10`)** on a physical Android phone or emulator (`minSdk 24+`). For **`lab-04`** and **`lab-05`**, grant **Physical Activity** and **Notifications** permissions when prompted, then shake or walk (`magnitude > 12f`) on the Step Counter screen to test step detection and 50-step Firebase/notification checkpoints.
