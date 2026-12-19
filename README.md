# Flip Clock (Android, Apple iOS & Windows)

Minimalist pure-black OLED **Flip Clock**, **Pomodoro Timer**, and **Stopwatch** for **Android** (`FlipClock.apk`), **Apple iPhone / iPad** (`FlipClock.ipa`), and **Windows PC** (`FlipClock.exe` — offline portable).

## Separate Tag-Only GitHub Actions Releases
Pushing normal commits does **not** create a release automatically. Push a platform-specific version tag (or run manually from the **Actions** tab) to build and release each platform independently:

1. **Android (`FlipClock.apk`)** — `.github/workflows/build-android.yml`
   - Tags: `android-v*` or `apk-v*` (e.g. `git tag android-v1.0.0 && git push origin android-v1.0.0`)
2. **Apple iOS (`FlipClock.ipa`)** — `.github/workflows/build-ios.yml`
   - Tags: `ios-v*` or `ipa-v*` (e.g. `git tag ios-v1.0.0 && git push origin ios-v1.0.0`)
3. **Windows PC (`FlipClock.exe` portable)** — `.github/workflows/build-windows.yml`
   - Tags: `win-v*`, `windows-v*`, or `exe-v*` (e.g. `git tag win-v1.0.0 && git push origin win-v1.0.0`)

Each app's **About** screen automatically displays the clean `vX.Y.Z` version from its release tag.

## Installation
- **Android**: Open **Releases** on GitHub and install `FlipClock.apk`.
- **Apple (iPhone / iPad)**: Open **Releases** on GitHub, download `FlipClock.ipa`, and sideload with **AltStore**, **SideStore**, **Sideloadly**, or **TrollStore**.
- **Windows PC**: Open **Releases** on GitHub, download `FlipClock.exe`, and double-click to run directly (works 100% offline).
