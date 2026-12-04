---
name: android-build-deploy
description: Build APK debug atau release, pasang ke perangkat target/emulator via adb (atau android CLI), jalankan aplikasi, dan ambil logcat terfilter untuk com.tactile.volume.
---

# Android Build & Deploy

Package aplikasi: `com.tactile.volume`

## 1. Build
- Debug APK:
  ```bash
  ./gradlew assembleDebug
  ```
- Unit test:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- Release APK (R8 aktif):
  ```bash
  ./gradlew assembleRelease
  ```

## 2. Pasang ke perangkat
Cek serial perangkat aktif:
```bash
adb devices
```
Jika lebih dari satu perangkat terhubung, selalu pakai `-s <serial>` (mis. `-s 127.0.0.1:16448` untuk MuMuPlayer atau serial OPPO A54):
```bash
adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk
```
Untuk release (sudah bertanda tangan):
```bash
adb -s <serial> install -r app/build/outputs/apk/release/app-release.apk
```

## 3. Jalankan aplikasi
```bash
adb -s <serial> shell am start -n com.tactile.volume/.MainActivity
```

## 4. Ambil logcat terfilter per package
```bash
PID=$(adb -s <serial> shell pidof -s com.tactile.volume)
adb -s <serial> logcat --pid="$PID" -v time
```
Atau bila proses belum/baru saja crash (capture tag & crash):
```bash
adb -s <serial> logcat -d -v time *:E AndroidRuntime:E | grep -E "com.tactile.volume|AndroidRuntime"
```
Bersihkan buffer sebelum reproduksi bug:
```bash
adb -s <serial> logcat -c
```
