# AGENTS.md — Tactile Volume Project Guide

## Project Context
- **Name / Package:** Tactile Volume (`com.tactile.volume`)
- **Tech Stack:** Native Android Kotlin + View/XML (no Jetpack Compose).
- **Target SDK:** `minSdk = 30`, `targetSdk = 30`, `compileSdk = 37`.
- **Primary Target Device:** OPPO A54 (`CPH2239`), Android 11, ColorOS 11.1, `720x1600` display.
- **Development Emulator:** MuMuPlayer (`127.0.0.1:16448`), Android 12 (`SM-S9180`), `1440x2560` @ `480 dpi`.

## Dependency & Architecture Rules
- **Do not add dependencies** or third-party libraries without explicit user approval.
- **No Jetpack Compose**, no internet permission, no analytics, no ads, no database, no root, no `AccessibilityService`, no polling/recurring timers/wake locks. Everything must be event-driven.
- AndroidX may only be added if strictly necessary and explicitly approved.
- Store preferences using `SharedPreferences` only.
- Work in stages: build, install on device/emulator, report results, and wait for approval before starting the next stage.
- Keep all code, comments, UI text, and documentation in **English**.

## Mandatory Rule: Graphify-First
This project uses **Graphify** (`graphify-out/`). See `.agents/rules/graphify.md` and `.agents/skills/graphify-first/SKILL.md`.
1. Before opening or modifying any code (including when debugging), run `graphify update .`, then `graphify query`, `graphify explain`, and/or `graphify path`.
2. State the queries used and their findings (affected symbols, callers, related files) before editing.
3. Files **not** covered by Graphify AST extraction:
   - `AndroidManifest.xml` and all XML files under `app/src/main/res/` (skipped by AST extractor).
   - `.kts` files (`build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`) are indexed as files but produce 0 AST symbols.
   - Read those files directly when relevant.
4. After code changes, run `graphify update .` to keep the graph current.

## Build & Test Commands
Project toolchain (`java@temurin-17.0.21.1+2`, `gradle@9.1.0`, `android-cli`, `uv`) and `ANDROID_HOME`/`ANDROID_SDK_ROOT` are managed via `mise` (`mise.toml`).
- **Build Debug APK:** `./gradlew assembleDebug` (or `mise run build-debug`)
- **Unit Tests:** `./gradlew testDebugUnitTest` (or `mise run test`)
- **Build Release APK (R8 enabled):** `./gradlew assembleRelease` (or `mise run build-release`)
- **Install to device/emulator:** `adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk`
- **Launch app:** `adb -s <serial> shell am start -n com.tactile.volume/.SettingsActivity`

## Performance Targets (Release Build on Physical Device)
| Metric | Target |
|---|---|
| Release APK size | `< 1 MB` |
| Idle floating button PSS memory | `< 30 MB` |
| Settings screen cold start | `< 500 ms` |
| Panel open latency after tap | `< 150 ms` |
| Idle CPU usage | `~ 0%` |

If any metric cannot be met on the target device, report the actual measurement, root cause, and options — never silently alter the targets.
