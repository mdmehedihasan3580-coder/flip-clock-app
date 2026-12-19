# Flip Clock (Android, Apple iOS & Windows)

Minimalist pure-black OLED **Flip Clock**, **Pomodoro Timer**, and **Stopwatch** for **Android** (`FlipClock.apk`), **Apple iPhone / iPad** (`FlipClock.ipa`), and **Windows PC** (`FlipClock.exe` — offline portable).

## Tag-Only Unified GitHub Actions Release
Pushing normal commits does **not** create a release automatically. When you are ready to release, push a version tag (e.g. `v1.0.0`):

```bash
git tag v1.0.0
git push origin v1.0.0
```

The single workflow (`.github/workflows/release.yml`) builds **Android**, **Apple iOS**, and **Windows** in parallel and attaches all three files together to one clean GitHub Release:
- **Android**: `FlipClock.apk`
- **Apple (iPhone / iPad)**: `FlipClock.ipa`
- **Windows PC**: `FlipClock.exe` *(portable, 100% offline)*

You can also run the workflow manually from the **Actions** tab (leave `version_tag` empty to build artifacts only without publishing a release). Each app's **About** screen automatically displays the exact `vX.Y.Z` version from the release tag.

## Installation
- **Android**: Open **Releases** on GitHub and install `FlipClock.apk`.
- **Apple (iPhone / iPad)**: Open **Releases** on GitHub, download `FlipClock.ipa`, and sideload with **AltStore**, **SideStore**, **Sideloadly**, or **TrollStore**.
- **Windows PC**: Open **Releases** on GitHub, download `FlipClock.exe`, and double-click to run directly (works 100% offline).
