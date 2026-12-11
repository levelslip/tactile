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

## Mandatory Rule: XERJ-First
This project uses **XERJ** (`http://localhost:9200`, prefix `tactile`, state in `~/.xerj/state/tactile`). See `.agents/rules/xerj.md` and `.agents/skills/xerj-first/SKILL.md`.
1. Before opening or modifying any code (including when debugging), query `xerj def "<symbol>" --prefix tactile`, `xerj search "<query>" --prefix tactile`, and/or MCP tools (`xerj_def`, `xerj_search`, `xerj_references`).
2. State the queries used and their findings (affected symbols, callers, related files) before editing.
3. Read targeted line ranges around cited hits; inspect `AndroidManifest.xml`, XML resources under `app/src/main/res/`, and `.kts` files directly when needed.
4. After code changes, refresh the index:
   ```sh
   xerj autoindex . --url http://127.0.0.1:9200 --prefix tactile --state-dir "$HOME/.xerj/state/tactile" --progress plain
   ```

## Build & Test Commands
Project toolchain (`java@temurin-17.0.21.1+2`, `gradle@9.9.3`, `android-cli`, `uv`) and `ANDROID_HOME`/`ANDROID_SDK_ROOT` are managed via `mise` (`mise.toml`); Kotlin compilation targets `jvmToolchain(17)` (JDK 17).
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
