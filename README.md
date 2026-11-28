# OmniKit

**Everything you need. All in one kit.**

**OmniKit** is a comprehensive, offline-first, privacy-focused native Android all-in-one utility ecosystem built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

> *A comprehensive collection of everyday utilities, productivity tools, calculators, converters, creative tools and device utilities.*

---

## Key Architecture & Design

- **102 Built-in Functional Utilities across 12 Departments**:
  - Calculation & Mathematics (15), Conversion & Measurement (14), Financial Utilities (7), Text & Language Processing (18), Document Management (4), Image Studio (7), Colour & Design Studio (7), Random Generation (10), Productivity & Time Management (8), Sensors & Hardware (6), Encoding & Security (3), and QR & Barcode Utilities (3).
- **Strictly Separated Customization (`Interface Style` × `Colour Theme`)**:
  - **50 Distinct Interface Styles** (`InterfaceStyleRegistry`) modifying card corners, borders, elevation, hard brutalist shadows, liquid/frosted glass alpha, background canvas patterns, typography pairing, and density.
  - **32 Built-in Colour Themes** (`ColorThemeRegistry`) including Pure OLED Black (`#000000`), High-Contrast Light/Dark, Solarized, Nord, Dracula, Gruvbox, Retro Terminal, Cyber Neon, and optional Android 12+ Material You Dynamic Color.
  - Persistent preferences via **Jetpack DataStore** and history/palettes/presets via **Room**.
- **Expanded About & Project Information Centre**:
  - Brand introduction, Creator profile (`cuntfucker`), 25 fictional project personas across 6 disciplines (explicitly labelled as fictional organizational personas), AI acknowledgements, Technology Stack with real Gradle dependency versions, What We Believe philosophy, Version 1.0 Changelog, Privacy & Permissions overview, and Open-Source Licences.

---

## Build & Test Instructions

Use `gradle` directly in this environment (do not create `local.properties`):

```bash
# Run unit & Robolectric UI tests
gradle :app:testDebugUnitTest

# Build debug APK
gradle :app:assembleDebug
```

---

## Permissions Rationale (Least Privilege)

| Permission | Reason |
| --- | --- |
| `CAMERA` (runtime) | Used only when opening Flashlight/Torch or Live QR/Barcode Scanner. Photo Picker fallback scans images without Camera permission. |
| `RECORD_AUDIO` (runtime) | Used only while Sound Level Detector is actively open to compute approximate dB SPL from PCM amplitude. Never recorded or saved. |
| `POST_NOTIFICATIONS` (runtime, API 33+) | Shows local completion alerts for Countdown, Pomodoro, and HIIT timers. |
| `VIBRATE` | Haptic touch feedback and timer completion vibration. |
| `INTERNET` / `ACCESS_NETWORK_STATE` | Optional manual refresh in Currency Converter (`open.er-api.com`). Every other tool runs 100% offline. |

Broad media permissions (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`) are **never** requested; image tools use the zero-permission Android Photo Picker and document tools use the Storage Access Framework (SAF).

---

## Platform & Release Notes (Version 1.0 — Build 1, 2026-11-27)

- **AVIF Image Export**: Android `Bitmap.CompressFormat` does not provide universal native AVIF encoding across API 24+; JPEG, PNG, and WebP are encoded natively, and AVIF selection clearly explains this limitation.
- **Legacy `.doc` Binary Files**: Modern `.docx`, `.pdf`, and `.txt`/`.csv`/`.md` files are parsed cleanly on-device. Binary OLE2 `.doc` uses best-effort text run extraction with clear fallback messaging.
- **Calibrations**: Microphone dB readings vary by device hardware and are clearly labeled as uncalibrated estimates. Screen Ruler supports manual calibration saved in DataStore.

---

## Open-Source Dependencies

- Jetpack Compose, Material 3, Navigation Compose, Room, DataStore, Lifecycle, WorkManager, CameraX, ExifInterface (Apache 2.0)
- ZXing Core (`com.google.zxing:core`) (Apache 2.0)
- Google ML Kit Barcode Scanning (`com.google.mlkit:barcode-scanning`) (Google APIs Terms of Service)
- PdfBox-Android (`com.tom-roush:pdfbox-android`) (Apache 2.0)
- Coil, OkHttp, Retrofit, Moshi (Apache 2.0)
- Bundled Google Fonts (SIL Open Font License 1.1)

---

## Credits & Acknowledgements

- **Project Creator & Product Direction:** `cuntfucker` (Original product concept, product direction, feature planning, utility catalogue planning, product requirements, customization philosophy, and overall application vision)
- **AI Assistance:** ChatGPT (OpenAI) and Gemini 4 Hydrogen (Google) — development and ideation support tools; product concept and direction belong exclusively to `cuntfucker`.
- **Team & Contributor Directory:** 25 fictional organizational personas included inside the in-app directory for presentation and discipline structure (explicitly labelled as fictional).
