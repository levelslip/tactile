# Development Environment Setup — Tactile Volume

This document records installed tool versions and steps to reproduce the development environment on macOS (Apple Silicon / `arm64`).

## 1. Environment & Toolchain Versions

| Component | Version / Status | Location / Notes |
|---|---|---|
| OS | macOS `27.2.1` (Build `26B131`, `arm64`) | Development host |
| Toolchain Manager | `mise` `2026.12.3` | Manages JDK, Gradle, `android-cli`, `uv`, `ANDROID_HOME`, and `PATH` (`~/.config/mise/config.toml` & `mise.toml`) |
| JDK (project & compile) | OpenJDK Temurin `17.0.21.1+2` | `mise.toml` (`~/.local/share/mise/installs/java/temurin-17.0.21.1+2`) + `/Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk` |
| JDK (global default) | OpenJDK Temurin `27.0.1.1+4` | `~/.config/mise/config.toml` (`java = "temurin"`) |
| Android CLI | `1.1.16919734` | Managed via `mise` |
| Android SDK | `~/Library/Android/sdk` | `ANDROID_HOME` & `ANDROID_SDK_ROOT` via `mise` `[env]` (+ `local.properties`) |
| SDK Platform (target) | `platforms/android-30` (rev `3.0.0`) | For `minSdk = 30` & `targetSdk = 30` |
| SDK Platform (compile) | `platforms/android-37.0` (rev `2.0.0`) | For `compileSdk = 37` |
| SDK Build-Tools | `37.0.0` (and `36.0.0`) | `~/Library/Android/sdk/build-tools/` |
| SDK Platform-Tools (`adb`) | `37.0.3` (`adb 1.0.41` / `37.0.3-16887417`) | `~/Library/Android/sdk/platform-tools/adb` (prioritized via `mise` `_.path`) |
| Gradle / Wrapper | `9.1.0` | `./gradlew` (and `gradle = "9.1.0"` in `mise.toml`) |
| Android Gradle Plugin | `9.0.1` | `gradle/libs.versions.toml` (built-in Kotlin) |
| JUnit | `4.13.2` | `app/build.gradle.kts` (`testImplementation`) |
| Git | `2.56.1` | Graphify hooks installed in `.git/hooks/` |
| Python (Graphify venv) | Python `3.13` (system `/usr/bin/python3`: `3.9.6`) | Managed via `uv` (`0.13.13` from `mise`) |
| Graphify (`graphifyy`) | `0.9.123` | `~/.local/bin/graphify` (`uv tool`) |

## 2. Reproducing Setup from Scratch

### A. Android Toolchain & Environment via `mise`
1. Ensure `mise` is installed and activated in your shell (`eval "$(~/.local/bin/mise activate zsh)"` in `~/.zshrc`).
2. Store Android environment variables in `~/.config/mise/config.toml`:
   ```toml
   [env]
   ANDROID_HOME = "{{env.HOME}}/Library/Android/sdk"
   ANDROID_SDK_ROOT = "{{env.HOME}}/Library/Android/sdk"
   _.path = [
     "{{env.HOME}}/Library/Android/sdk/platform-tools",
     "{{env.HOME}}/Library/Android/sdk/emulator"
   ]
   ```
3. Install project tools from `mise.toml` (JDK 17, Gradle 9.1.0, Android CLI, uv):
   ```bash
   mise trust
   mise install
   ```
   For macOS JDK integration:
   ```bash
   sudo mkdir -p /Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk
   sudo ln -s ~/.local/share/mise/installs/java/temurin-17.0.21.1+2/Contents /Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk/Contents
   ```
4. Install required Android SDK packages:
   ```bash
   android sdk install platforms/android-30 platforms/android-37.0 build-tools/37.0.0 platform-tools
   ```
5. Verify build and unit tests using Gradle Wrapper (or `mise` tasks):
   ```bash
   mise run build-debug
   mise run test
   ```

### B. Graphify
1. Install `graphifyy` (PyPI, double `y`) via `uv`:
   ```bash
   uv tool install graphifyy
   ```
2. Install project integration and Git hooks in repo root:
   ```bash
   graphify install --project --platform antigravity
   graphify hook install
   ```
3. Extract the initial code graph (local, no API key):
   ```bash
   graphify extract . --code-only
   graphify cluster-only . --no-label --no-viz
   ```

### C. Graphify File Coverage
- **Fully covered (AST symbols):** `.kt` files and Python scripts under `.agents/skills/r8-analyzer/scripts/`.
- **Indexed as files, 0 AST symbols:** `.kts` files (`build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`).
- **Not covered (skipped by AST extractor):** `AndroidManifest.xml` and all XML resources under `app/src/main/res/`. Read these directly when relevant.

### D. Installed Skills (`.agents/skills/`)
- Official (`android skills add <id> --project=. --agent=antigravity`): `android-cli`, `r8-analyzer`.
- Graphify (`graphify install --project --platform antigravity`): `graphify`.
- Project custom skills: `graphify-first`, `android-build-deploy`, `perf-check`, `coloros-check`.

## 3. Device / Emulator Verification

### MuMuPlayer Emulator (Development)
```bash
/Applications/MuMuPlayer.app/Contents/MacOS/MuMuEmulator.app/Contents/MacOS/tools/adb connect 127.0.0.1:16448
adb -s 127.0.0.1:16448 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s 127.0.0.1:16448 shell am start -W -n com.tactile.volume/.SettingsActivity
```
Observed `getprop` values on MuMuPlayer:
- `ro.product.model`: `SM-S9180` *(physical target is `CPH2239`)*
- `ro.build.version.release`: `12` *(physical target is `11`)*
- `ro.build.version.opporom`: *(empty — not ColorOS)*
- `wm size`: `1440x2560` *(physical target is `720x1600`)*
- `wm density`: `480`

### Physical OPPO A54 (CPH2239)
Enable **Developer Options** & **USB Debugging**, connect USB cable, and run:
```bash
adb devices
adb -s <serial> shell getprop ro.product.model          # expected: CPH2239
adb -s <serial> shell getprop ro.build.version.release  # expected: 11
adb -s <serial> shell getprop ro.build.version.opporom
adb -s <serial> shell wm size                           # expected: 720x1600
adb -s <serial> shell wm density
```
