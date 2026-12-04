<p align="center">
  <img src="fastlane/metadata/android/en-US/images/icon.png" alt="Tactile Volume Icon" width="96" />
</p>

<h1 align="center">Tactile Volume</h1>

<p align="center">
  A lightweight, privacy-first Android utility to control Media volume without pressing physical hardware buttons.
</p>

<p align="center">
  <a href="https://github.com/levelslip/tactile/releases"><img src="https://img.shields.io/github/v/release/levelslip/tactile?label=Release" alt="Latest Release" /></a>
  <img src="https://img.shields.io/badge/Android-11%2B%20(API%2030%2B)-3DDC84" alt="Android 11+" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue.svg" alt="MIT License" /></a>
</p>

---

**Tactile Volume** lets you trigger Media (`STREAM_MUSIC`) volume up/down steps from anywhere on your screen while surfacing Android's native system volume slider. Designed to feel effortless on everyday hardware (built and tested on OPPO A54 / ColorOS 11.1), the app stays under 150 KB with zero ads, zero tracking, and zero background polling.

## Screenshots

<p align="center">
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Settings and Floating Button" width="220" />
  &nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Floating + and - Popup" width="220" />
  &nbsp;&nbsp;
  <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="Native System Volume Slider" width="220" />
</p>

## Features

Choose any combination of three entry points depending on how you prefer to adjust volume:

- **Floating Button** — A draggable edge button that snaps neatly to the left or right edge of your screen, remembers its position across rotations, and fades when idle. Tapping it reveals compact **+** / **-** controls in place; tapping outside closes them again. Customizable size (`40–72 dp`) and idle opacity (`25–100%`).
- **Persistent Notification** — A silent, low-priority status bar notification with direct **Down** and **Up** buttons.
- **Quick Settings Tile** — Pull down Quick Settings and tap **Media Volume** to open a clean Up/Down dialog. Tile-only mode runs **zero** background services when the Floating Button and Persistent Notification are turned off.
  - *Adding the tile on Android 11:* Swipe down the notification shade twice, tap the **Edit** (pencil) button, and drag **Media Volume** into your active tiles.
- **Native System Integration** — Follows your device Light or Dark theme automatically and keeps Android's built-in volume slider synchronized.

## Download & Installation

1. Download the latest signed APK from [**GitHub Releases**](https://github.com/levelslip/tactile/releases).
2. Open the downloaded `.apk` file on your Android 11+ device and allow installation from your browser or file manager if prompted.
3. Open **Tactile Volume**, turn on your preferred entry point, and grant **Display over other apps** if using the Floating Button.

## Permissions & Privacy

Tactile Volume requests only the minimum permissions required for its features:

| Permission | Why it is needed |
|---|---|
| **Display over other apps** (`SYSTEM_ALERT_WINDOW`) | Only needed if you enable the Floating Button. On Android 11, opening this setting shows the app list—select **Tactile Volume** and allow it. |
| **Foreground service** (`FOREGROUND_SERVICE`) | Keeps the Floating Button or Persistent Notification active reliably. Not started when using only the Quick Settings Tile. |
| **Run at startup** (`RECEIVE_BOOT_COMPLETED`) | Optional; restores active entry points automatically after reboot when **Start After Reboot** is enabled. |

- **No Internet permission** — Tactile Volume cannot send or receive data online.
- **No AccessibilityService, root, ads, analytics, databases, or wake locks.**

## ColorOS / OPPO Background Tips

Aggressive battery managers (such as ColorOS 11 on OPPO devices) may stop background overlays during memory cleanup. If the Floating Button or Notification closes unexpectedly:

1. Enable **Auto-launch** (*App Info -> Battery usage / App management*).
2. Enable **Allow background activity** (*Battery usage*).
3. Set **Battery optimization -> Don't optimize** (via the *Permissions & Battery* section in the app).
4. Enable **Display over other apps** (via *Permissions & Battery*).
5. **Lock Tactile Volume in Recent Apps** from the app switcher.

---

For building from source, architecture notes, and benchmark reports, see [Development Guide](docs/DEVELOPMENT.md), [Toolchain Setup](docs/SETUP.md), and [Performance Report](docs/performance.md).

## License

Released under the [MIT License](LICENSE).
