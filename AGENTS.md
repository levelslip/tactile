# AGENTS.md — Panduan Proyek Tactile Volume

## Konteks Proyek
- **Nama / Package:** Tactile Volume (`com.tactile.volume`)
- **Teknologi:** Android native Kotlin + View/XML (tanpa Jetpack Compose).
- **Target SDK:** `minSdk = 30`, `targetSdk = 30`, `compileSdk = 37`.
- **Perangkat Target Utama:** OPPO A54 (`CPH2239`), Android 11, ColorOS 11.1, layar `720x1600`.
- **Emulator Pengembangan:** MuMuPlayer (`127.0.0.1:16448`), Android 12 (`SM-S9180`), layar `1440x2560` @ `480 dpi`.

## Aturan Ketergantungan & Arsitektur
- **Dilarang menambah dependensi** atau library pihak ketiga tanpa persetujuan eksplisit pengguna.
- **Tanpa Jetpack Compose**, tanpa izin internet, tanpa analytics, tanpa iklan, tanpa database, tanpa root, tanpa `AccessibilityService`, tanpa polling/timer berulang/wake lock.
- AndroidX hanya boleh ditambahkan jika benar-benar diperlukan dan telah disetujui.
- Pengaturan disimpan cukup dengan `SharedPreferences`.
- Semua perubahan dikerjakan per tahap: build, pasang di perangkat/emulator, laporkan hasil, dan tunggu persetujuan sebelum lanjut ke tahap berikutnya.

## Aturan Wajib: Graphify-First
Proyek ini menggunakan **Graphify** (`graphify-out/`). Lihat juga aturan di `.agents/rules/graphify.md` dan skill `.agents/skills/graphify-first/SKILL.md`.
1. Sebelum membuka atau mengubah kode (termasuk saat debugging), jalankan `graphify update .`, lalu `graphify query`, `graphify explain`, dan/atau `graphify path`.
2. Sebutkan query yang dipakai beserta temuannya (simbol terdampak, pemanggil, file terkait) sebelum menyunting.
3. File yang **tidak** tercakup AST Graphify:
   - `AndroidManifest.xml` dan seluruh file XML di `app/src/main/res/` (dilewati oleh AST extractor).
   - File `.kts` (`build.gradle.kts`, `app/build.gradle.kts`, `settings.gradle.kts`) masuk indeks file tetapi menghasilkan 0 simbol AST.
   - File-file tersebut wajib dibaca langsung saat relevan.
4. Setelah selesai mengubah kode, jalankan `graphify update .` agar graph tetap mutakhir.

## Perintah Build & Test
Toolchain proyek (`java@temurin-17.0.21.1+2`, `gradle@9.1.0`, `android-cli`, `uv`) serta `ANDROID_HOME`/`ANDROID_SDK_ROOT` dikelola melalui `mise` (`mise.toml`).
- **Build Debug APK:** `./gradlew assembleDebug` (atau `mise run build-debug`)
- **Unit Test:** `./gradlew testDebugUnitTest` (atau `mise run test`)
- **Build Release APK (R8 aktif):** `./gradlew assembleRelease` (atau `mise run build-release`)
- **Pasang ke perangkat/emulator:** `adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk`
- **Jalankan aplikasi:** `adb -s <serial> shell am start -n com.tactile.volume/.MainActivity`

## Batas Performa (Target di Build Release, Perangkat Asli)
| Metrik | Target |
|---|---|
| Ukuran APK release | `< 1 MB` |
| Memori PSS saat tombol melayang idle | `< 30 MB` |
| Cold start layar pengaturan | `< 500 ms` |
| Panel muncul setelah diketuk | `< 150 ms` |
| CPU saat idle | `~ 0%` |

Jika ada metrik yang tidak tercapai di perangkat target, laporkan angka aktual, penyebab, dan opsinya — jangan mengubah target diam-diam.
