# Flip Clock (Android & Apple iOS)

Minimalist pure-black OLED **Flip Clock**, **Pomodoro Timer**, and **Stopwatch** for **Android** (`FlipClock.apk`) and **Apple iPhone / iPad** (`FlipClock.ipa`).

## Independent GitHub Actions Releases
This repository has **two separate GitHub Actions workflows** so Android and Apple builds never wait for each other:
1. **`Build & Release Android APK`** (`.github/workflows/build-android.yml`) — runs on `ubuntu-latest`, compiles Gradle/Kotlin, and immediately publishes **`FlipClock.apk`** to GitHub Releases.
2. **`Build & Release Apple IPA`** (`.github/workflows/build-ios.yml`) — runs in parallel on `macos-latest`, bundles the app into `ios/FlipClock`, compiles with Xcode, and publishes **`FlipClock.ipa`** to the release as soon as it finishes.

## Installation
- **Android**: Open **Releases** on GitHub and install `FlipClock.apk`.
- **Apple (iPhone / iPad)**: Open **Releases** on GitHub, download `FlipClock.ipa`, and install it with **AltStore**, **SideStore**, **Sideloadly**, or **TrollStore** (or open the web app in Safari and tap **Share → Add to Home Screen**).
