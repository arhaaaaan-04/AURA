# AURA OS

**Arhaan's Unified Responsive Assistant**  
*Beyond Intelligence. Into Presence.*

AURA is being developed as a voice-first AI smart-display product, with a long-term path toward a dedicated Android-based operating system for a 10-inch landscape touchscreen.

Creator: Arhaan Khan

## Current development status

- `app/`: native Android/Kotlin + Jetpack Compose voice-first interface prototype.
- `backend/`: provider-independent FastAPI foundation for the future AI service.
- `assets/` and the web shell: retained as earlier project foundations.

The Android app currently demonstrates the animated AURA character and tap-to-talk speech recognition. **It does not yet generate real AI answers.** Its current spoken response is a placeholder. Speech recognition depends on Android's installed speech service and may require network access.

The backend currently provides a health endpoint and a guarded chat endpoint contract. It deliberately returns a service-unavailable response until an AI provider adapter and server-side credentials are configured.

This repository is **not yet a complete operating system or a production-ready commercial device**. AOSP platform work, device-specific drivers, production authentication, abuse protection, privacy review and physical hardware validation remain future work.

## Android prototype build

Requirements: Android Studio, Android SDK 35, JDK 17 and Gradle 8.9.

Open the repository root in Android Studio and run the `app` configuration on an emulator or Android device. The app requests landscape orientation and immersive full-screen mode.

GitHub Actions builds a debug APK. A successful CI build verifies compilation only; it does not certify runtime behaviour, AOSP compatibility or hardware support.

## Backend foundation

See [backend/README.md](backend/README.md).

The backend keeps provider credentials server-side, validates input, avoids storing conversation history, and does not pretend to answer when no provider is configured. Do not expose it publicly until authentication, rate limiting, monitoring, TLS, and a real provider adapter are implemented and reviewed.

## Planned product architecture

- **AURA Experience:** animated character, voice interaction and touch UI.
- **AURA Intelligence:** provider adapter, speech pipeline and optional user-approved memory.
- **AURA Service:** secure server-side AI routing and device configuration.
- **AOSP Platform:** eventual launcher, system integration, HAL, kernel and device configuration.
- **AURA Hardware:** display, audio, wireless, power and physical microphone mute.

## Project rules

Preserve working code, make incremental changes, never commit secrets, distinguish simulated features from real integrations, and do not select or purchase hardware before compatibility research.
