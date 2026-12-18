# FearLess — Smartwatch-Assisted Biofeedback and Gradual Exposure System

> **Developers:** Ahmet Faruk KOÇ, Ekmel Berat ŞOGEN  
> **School:** Teknopark İstanbul Vocational and Technical Anatolian High School, Türkiye  
> **Platform:** Android (Kotlin, Jetpack Compose, Material 3, Android 14 / API 34)  
> **Target Hardware:** **TECNO Watch Pro 2** (Bluetooth LE GATT Heart Rate Profile `0x180D` / `0x2A37`)  

---

## 1. System Architecture and Key Features

1. **Dual Operating Modes (With Watch / Without Watch):**
   - **With Watch Mode (`WITH_WATCH`):** The 48-hour autonomous assessment test divides the total duration equally among active phobias (`48 hours / 9 phobias = 5 hours 20 minutes per phobia`). Phobias appear in randomized order, while each phobia progresses internally from Level 1 to Level 4. Phobias that trigger a physiological response during the test are enrolled in therapy; during therapy, the current exposure level is maintained until heart rate stabilizes (`±6 BPM` for 5 seconds).
   - **Without Watch Mode (`WITHOUT_WATCH`):** Bypasses the 48-hour assessment phase and displays phobia stimuli from the screen corner at random intervals (3–7 minutes). Immediately after the stimulus disappears, a **0–10 SUDS Fear Rating Window** opens (`0–4 Normal`, `4–7 Afraid`, `7–10 High Phobia`).
2. **Background-Removed, Full-Opacity Corner Stimuli:**
   - Backgrounds of 36 real stock images (9 phobias × 4 levels) have been removed (`92 dp`, `PHOTO_TRANSPARENCY_ALPHA = 1.0f`, slow gliding motion along screen corners/edges, 60–120 seconds display duration).
3. **Live BLE Heart Rate Pre-fetch:**
   - In watch mode, a fresh heart rate reading is requested from the smartwatch via `TecnoWatchBleProvider.requestFreshHeartRate()` right before each stimulus is displayed. All simulation loops have been completely removed.
4. **Bilingual Support (TR / EN) and Data Export:**
   - Instant Turkish / English language switching is available via the Settings screen.
   - Session (`ExposureSession`) and assessment (`AssessmentRecord`) logs can be exported in **CSV** and **JSON** formats (`DataExportHelper`).

---

## 2. Core Configuration (`FearlessAdaptiveDefaults.kt`)

```kotlin
const val OVERLAY_INTERVAL_MINUTES: Int = 5
const val STIMULUS_MIN_DURATION_SECONDS: Int = 60
const val STIMULUS_MAX_DURATION_SECONDS: Int = 120
const val TWO_DAY_ASSESSMENT_HOURS: Int = 48
const val PHOTO_CORNER_SIZE_DP: Int = 92
const val PHOTO_TRANSPARENCY_ALPHA: Float = 1.0f
const val HEART_RATE_STABILIZATION_DELTA_THRESHOLD_BPM: Int = 6
const val STABILIZATION_REQUIRED_SECONDS: Int = 5
```

---

## 3. Unit Tests and Project Report

- **Unit Tests (`app/src/test/java/com/fearless/app/BiofeedbackAlgorithmTest.kt`):**
  - Heart rate stabilization threshold (`±6 BPM`), `48h / N` quota division (`19,200,000 ms`), SUDS (`0–4 / 4–7 / 7–10`) classification, and bilingual phobia labels are verified with JUnit4:
  ```powershell
  .\gradlew.bat testDebugUnitTest assembleDebug
  ```
- **English Project Report:** `FearLess_Project_Report.pdf` (3 pages, Arial 11 pt, 1.5 line spacing; generator script: `generate_report.py`).
