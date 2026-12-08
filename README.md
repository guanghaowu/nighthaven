# NightHaven (栖夜)

<p align="left">
  <a href="https://github.com/guanghaowu/nighthaven/actions/workflows/android-ci.yml"><img src="https://github.com/guanghaowu/nighthaven/actions/workflows/android-ci.yml/badge.svg" alt="Android CI"></a>
  <img src="https://img.shields.io/badge/APK-1.16%20MB-F4B860" alt="APK Size">
  <img src="https://img.shields.io/badge/Internet%20Permission-NONE-7FB69E" alt="Zero Internet Permission">
  <img src="https://img.shields.io/badge/License-MIT-blue" alt="MIT License">
</p>

**English** | [简体中文](README_ZH.md)

> **A 1.16 MB, zero-internet, dorm-silent Android nocturnal sanctuary & anti-doomscrolling companion — built with native Kotlin + Jetpack Compose, preserving 100% of system Full-Screen Gestures.**

**NightHaven** is designed for people who find themselves mindlessly pulled into late-night livestreams, short-form videos, or softcore feeds when stressed or lonely — and who are tired of preachy blockers that reset streaks to zero or get killed by a single swipe in Recents.

Instead of shame, it combines **adaptive cognitive friction**, **silent linear-motor affective haptics**, and a **non-punitive living flame companion**.

---

## Key Features

* **Physically Air-Gapped Privacy**: Deliberately omits `android.permission.INTERNET` in `AndroidManifest.xml`. The Accessibility Service sets `canRetrieveWindowContent="false"` (reads package switches only — never messages, passwords, or screen text). Includes one-tap local JSON backup & restore.
* **Zero-Black-Screen Minimalist Sanctuary (100% Full-Screen Gestures Preserved)**: Does **not** hijack `CATEGORY_HOME` (avoiding Xiaomi HyperOS's infamous 3-button navigation downgrade). Renders an instant `<5ms`, edge-to-edge (`fitInsetsTypes = 0`) `TYPE_APPLICATION_OVERLAY` sanctuary on unlock or Home swipe across major OEM launchers (Xiaomi/HyperOS, Huawei, Honor, OPPO, vivo, Samsung, Pixel), with a deliberate 1.5s hold-to-exit safety hatch.
* **3-Tier Adaptive Night Friction**: Gentle 8s pause during the day; escalates during your custom high-risk night window (`15s haptic breathing` → `20s + 2 mental math puzzles` → `45s + sober commitment typing`).
* **100% Extensible App Pickers**: Searchable full-device pickers for both **Monitored Distraction Apps** and **Minimalist Sanctuary Whitelist** (audio, reading, meditation, and utility apps).
* **Silent Dorm-Safe Affective Haptics**: Synthesizes 3-level (`Gentle / Balanced / Deep`) 4s inhale / 6s exhale waveforms via `VibrationEffect` for X-axis linear motors, plus a Pure-Black Eyes-Closed mode and a 10-second **Tactile Ignition** onboarding ritual.
* **Memory-Aware Living Flame & Ember Ritual**: Natural blinking, Hold-to-Hug crescent eyes with synced heartbeat haptics, 7-day local behavioral attribution insights, a 26-particle physics **"Burn-a-Worry"** bedtime closure ritual, and 22 evidence-based dark micro-cards.
* **Ultra-Light & Low-Power**: **1.16 MB** R8-shrunk Release APK, off-screen/background animation pause (`0%` GPU when hidden), and `typeWindowStateChanged`-only accessibility filtering.

---

## Download

Grab the latest signed Release APK from [GitHub Releases](https://github.com/guanghaowu/nighthaven/releases).

## Build & Test Locally

```bash
# Run all 7 pure-domain JVM unit test suites
./gradlew testDebugUnitTest

# Build R8-shrunk Release APK (automatically falls back to debug signing when keystore.properties is absent)
./gradlew assembleRelease
```

See [ARCHITECTURE.md](ARCHITECTURE.md) for the Clean Architecture layers and [SECURITY.md](SECURITY.md) for the privacy audit details.

## License

MIT License — see [LICENSE](LICENSE).
