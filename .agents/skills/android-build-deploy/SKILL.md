---
name: android-build-deploy
description: Build debug or release APK, install onto target device/emulator via adb (or android CLI), launch the app, and capture filtered logcat for com.tactile.volume.
---

# Android Build & Deploy

Application package: `com.tactile.volume`

## 1. Build
- Debug APK:
  ```bash
  ./gradlew assembleDebug
  ```
- Unit tests:
  ```bash
  ./gradlew testDebugUnitTest
  ```
- Release APK (R8 enabled):
  ```bash
  ./gradlew assembleRelease
  ```

## 2. Install to Device
Check active device serials:
```bash
adb devices
```
If multiple devices are connected, always pass `-s <serial>` (e.g. `-s 127.0.0.1:16448` for MuMuPlayer or the OPPO A54 serial):
```bash
adb -s <serial> install -r app/build/outputs/apk/debug/app-debug.apk
```
For signed release builds:
```bash
adb -s <serial> install -r app/build/outputs/apk/release/app-release.apk
```

## 3. Launch App
```bash
adb -s <serial> shell am start -n com.tactile.volume/.SettingsActivity
```

## 4. Capture Filtered Logcat
```bash
PID=$(adb -s <serial> shell pidof -s com.tactile.volume)
adb -s <serial> logcat --pid="$PID" -v time
```
Or if the process crashed before PID lookup:
```bash
adb -s <serial> logcat -d -v time '*:E' AndroidRuntime:E | grep -E "com.tactile.volume|AndroidRuntime"
```
Clear buffer before reproducing a bug:
```bash
adb -s <serial> logcat -c
```
