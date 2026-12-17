# Flip Clock (Android, Apple iOS & Windows)

Minimalist pure-black OLED **Flip Clock**, **Pomodoro Timer**, and **Stopwatch** for **Android** (`FlipClock.apk`), **Apple iPhone / iPad** (`FlipClock.ipa`), and **Windows PC** (`FlipClock.exe` — offline portable).

## Independent GitHub Actions Releases
This repository has **three separate GitHub Actions workflows** so Android, Apple, and Windows builds never wait for each other:
1. **`Build & Release Android APK`** (`.github/workflows/build-android.yml`) — runs on `ubuntu-latest` and immediately publishes **`FlipClock.apk`** to GitHub Releases.
2. **`Build & Release Apple IPA`** (`.github/workflows/build-ios.yml`) — runs in parallel on `macos-latest` and publishes **`FlipClock.ipa`** to GitHub Releases on completion.
3. **`Build & Release Windows EXE`** (`.github/workflows/build-windows.yml`) — runs in parallel on `windows-latest` and publishes standalone offline **`FlipClock.exe`** to GitHub Releases on completion.

## Installation
- **Android**: Open **Releases** on GitHub and install `FlipClock.apk`.
- **Apple (iPhone / iPad)**: Open **Releases** on GitHub, download `FlipClock.ipa`, and sideload with **AltStore**, **SideStore**, **Sideloadly**, or **TrollStore**.
- **Windows PC**: Open **Releases** on GitHub, download `FlipClock.exe`, and double-click to run directly (works 100% offline).
