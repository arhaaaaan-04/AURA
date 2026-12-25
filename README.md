# AURA OS

**Arhaan's Unified Responsive Assistant**  
*Beyond Intelligence. Into Presence.*

AURA OS is a device-first Android-based operating-system project for a custom 10-inch landscape household AI smart display.

Creator: Arhaan Khan

## Current status — v0.1.0 foundation

- `prototype/` retains the original static PWA foundation.
- `app/` is a native Android prototype built with Kotlin and Jetpack Compose.

The native app is an early interface prototype, **not a complete operating system**. It does not yet contain AOSP modifications, a real AI backend, voice recognition, household authentication, cloud integrations or hardware drivers.

## Build

Requirements: Android Studio, Android SDK 35, JDK 17 and Gradle 8.9.

Open the repository root in Android Studio and run the `app` configuration on an emulator or Android device. The app requests landscape orientation and immersive full-screen mode.

## Current prototype features

- Landscape AURA dashboard
- Six-section navigation: Home, Talk, Study, Focus, Music and Connect
- Local clock and member selector demo
- Local Focus timer
- Settings dialog with prototype-only toggles
- Explicit offline/demo status
- No external accounts or API keys

GitHub Actions builds a debug APK. A successful build verifies compilation only; it does not certify AOSP compatibility or hardware support.

## Architecture

- AURA OS Shell: launcher, navigation, settings and system experience
- AURA Intelligence: AI routing, voice, memory, study and connectors
- AOSP Platform: Android framework, HAL, kernel and device configuration
- AURA Hardware: display, audio, wireless, power and physical microphone mute

## Project rules

Preserve working code, make incremental changes, never commit secrets, distinguish simulated features from real integrations, and do not select or purchase hardware before compatibility research.
