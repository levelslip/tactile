# Setup Lingkungan Pengembangan — Tactile Volume

Dokumen ini mencatat versi tool yang terpasang dan langkah untuk mengulang setup lingkungan pengembangan di macOS (Apple Silicon / `arm64`).

## 1. Versi Lingkungan & Toolchain (Tercatat saat setup)

| Komponen | Versi / Status | Lokasi / Catatan |
|---|---|---|
| OS | macOS `27.2.1` (Build `26B131`, `arm64`) | Host pengembangan |
| Toolchain Manager | `mise` `2026.12.3` | Mengelola JDK, Gradle, `android-cli`, `uv`, `ANDROID_HOME`, dan `PATH` (`~/.config/mise/config.toml` & `mise.toml`) |
| JDK (proyek & compile) | OpenJDK Temurin `17.0.21.1+2` | `mise.toml` (`~/.local/share/mise/installs/java/temurin-17.0.21.1+2`) + `/Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk` |
| JDK (global default) | OpenJDK Temurin `27.0.1.1+4` | `~/.config/mise/config.toml` (`java = "temurin"`) |
| Android CLI | `1.1.16919734` | Dikelola via `mise` |
| Android SDK | `~/Library/Android/sdk` | `ANDROID_HOME` & `ANDROID_SDK_ROOT` via `mise` `[env]` (+ `local.properties`) |
| SDK Platform (target) | `platforms/android-30` (rev `3.0.0`) | Untuk `minSdk = 30` & `targetSdk = 30` |
| SDK Platform (compile) | `platforms/android-37.0` (rev `2.0.0`) | Untuk `compileSdk = 37` |
| SDK Build-Tools | `37.0.0` (dan `36.0.0`) | `~/Library/Android/sdk/build-tools/` |
| SDK Platform-Tools (`adb`) | `37.0.3` (`adb 1.0.41` / `37.0.3-16887417`) | `~/Library/Android/sdk/platform-tools/adb` (diprioritaskan via `mise` `_.path`) |
| Gradle / Wrapper | `9.1.0` | `./gradlew` (dan `gradle = "9.1.0"` di `mise.toml`) |
| Android Gradle Plugin | `9.0.1` | `gradle/libs.versions.toml` (built-in Kotlin) |
| JUnit | `4.13.2` | `app/build.gradle.kts` (`testImplementation`) |
| Git | `2.56.1` | Hook Graphify terpasang di `.git/hooks/` |
| Python (Graphify venv) | Python `3.13` (system `/usr/bin/python3`: `3.9.6`) | Dikelola via `uv` (`0.13.13` dari `mise`) |
| Graphify (`graphifyy`) | `0.9.123` | `~/.local/bin/graphify` (`uv tool`) |

## 2. Mengulang Setup dari Awal

### A. Toolchain Android & Environment via `mise`
1. Pastikan `mise` terpasang dan aktif di shell (`eval "$(~/.local/bin/mise activate zsh)"` di `~/.zshrc`).
2. Simpan environment Android di `~/.config/mise/config.toml`:
   ```toml
   [env]
   ANDROID_HOME = "{{env.HOME}}/Library/Android/sdk"
   ANDROID_SDK_ROOT = "{{env.HOME}}/Library/Android/sdk"
   _.path = [
     "{{env.HOME}}/Library/Android/sdk/platform-tools",
     "{{env.HOME}}/Library/Android/sdk/emulator"
   ]
   ```
3. Pasang tool proyek dari `mise.toml` (JDK 17, Gradle 9.1.0, Android CLI, uv):
   ```bash
   mise trust
   mise install
   ```
   Untuk integrasi JDK di macOS:
   ```bash
   sudo mkdir -p /Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk
   sudo ln -s ~/.local/share/mise/installs/java/temurin-17.0.21.1+2/Contents /Library/Java/JavaVirtualMachines/temurin-17.0.21.1+2.jdk/Contents
   ```
4. Pasang komponen SDK yang dibutuhkan:
   ```bash
   android sdk install platforms/android-30 platforms/android-37.0 build-tools/37.0.0 platform-tools
   ```
5. Verifikasi build dan unit test dengan Gradle Wrapper (atau task `mise`):
   ```bash
   mise run build-debug
   mise run test
   ```

### B. Graphify
1. Pasang `graphifyy` (PyPI, dua huruf `y`) via `uv`:
   ```bash
   uv tool install graphifyy
   ```
2. Pasang integrasi proyek dan Git hook di root repo:
   ```bash
   graphify install --project --platform antigravity
   graphify hook install
   ```
3. Ekstrak graph kode awal (lokal, tanpa API key):
   ```bash
   graphify extract . --code-only
   graphify cluster-only . --no-label --no-viz
   ```

### C. Cakupan File Graphify (Hasil Uji)
- **Tercakup penuh (simbol AST):** `.kt` (`MainActivity.kt`, `SanityTest.kt`), serta skrip Python di `.agents/skills/r8-analyzer/scripts/`.
- **Masuk daftar file, 0 simbol AST:** `.kts` (`build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`).
- **Tidak tercakup (dilewati AST extractor):** `AndroidManifest.xml` dan seluruh resource XML di `app/src/main/res/` (`activity_main.xml`, `strings.xml`, `themes.xml`, drawable/mipmap XML). File-file ini harus dibaca langsung saat relevan.

### D. Skill Terpasang (`.agents/skills/`)
- Resmi (`android skills add <id> --project=. --agent=antigravity`): `android-cli`, `r8-analyzer`.
- Graphify (`graphify install --project --platform antigravity`): `graphify`.
- Kustom proyek: `graphify-first`, `android-build-deploy`, `perf-check`, `coloros-check`.

## 3. Verifikasi Perangkat / Emulator

### Emulator MuMuPlayer (pengembangan)
```bash
/Applications/MuMuPlayer.app/Contents/MacOS/MuMuEmulator.app/Contents/MacOS/tools/adb connect 127.0.0.1:16448
adb -s 127.0.0.1:16448 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s 127.0.0.1:16448 shell am start -W -n com.tactile.volume/.MainActivity
```
Hasil `getprop` pada MuMuPlayer saat setup:
- `ro.product.model`: `SM-S9180` (berbeda dari perangkat target fisik `CPH2239`)
- `ro.build.version.release`: `12` (target fisik: `11`)
- `ro.build.version.opporom`: *(kosong — bukan ColorOS)*
- `wm size`: `1440x2560` (target fisik: `720x1600`)
- `wm density`: `480`

### Perangkat Asli OPPO A54 (CPH2239)
Aktifkan **Opsi Pengembang** & **USB Debugging**, hubungkan kabel USB, lalu jalankan:
```bash
adb devices
adb -s <serial> shell getprop ro.product.model          # harapan: CPH2239
adb -s <serial> shell getprop ro.build.version.release  # harapan: 11
adb -s <serial> shell getprop ro.build.version.opporom
adb -s <serial> shell wm size                           # harapan: 720x1600
adb -s <serial> shell wm density
```
