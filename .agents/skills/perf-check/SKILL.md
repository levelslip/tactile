---
name: perf-check
description: Measure release build performance metrics on device: APK size, cold start (am start -W), PSS memory (dumpsys meminfo), and idle CPU, then record in docs/performance.md.
---

# Performance Check

All performance measurements must be taken on a **release build** on the target device (not only debug/emulator).

## 1. Release APK Size (< 1 MB)

```bash
ls -lh app/build/outputs/apk/release/*.apk
stat -f "%z bytes" app/build/outputs/apk/release/*.apk
```

Optional APK breakdown: `android analyze app/build/outputs/apk/release/app-release.apk`

## 2. Settings Screen Cold Start (< 500 ms)

Ensure the process is stopped before measuring:

```bash
adb -s <serial> shell am force-stop com.tactile.volume
adb -s <serial> shell am start -W -n com.tactile.volume/.SettingsActivity
```

Record `TotalTime` (ms) across at least 3 runs (report median and range).

## 3. Idle Floating Button PSS Memory (< 30 MB)

Close the Activity, leave the floating overlay/service idle for a few seconds, then measure:

```bash
adb -s <serial> shell dumpsys meminfo com.tactile.volume
```

Record `TOTAL PSS` (in KB, converted to MB) plus Dalvik/Native/Graphics breakdown.

## 4. Idle CPU (~ 0%)

```bash
adb -s <serial> shell top -b -n 3 -d 2 -p "$(adb -s <serial> shell pidof -s com.tactile.volume)"
```

Confirm zero polling, recurring timers, or active wake locks (`adb -s <serial> shell dumpsys power | grep -i tactile`).

## 5. Reporting

Record raw measurements (device, Android version, date, raw numbers, pass/fail status) in `docs/performance.md`. Never silently alter targets if a metric misses.
