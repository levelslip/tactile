# Performance Report — Tactile Volume (Release)

## Test Environment

- **Build:** `com.tactile.volume` `0.1.0` (`versionCode = 1`), signed Release APK (`APK Signature Scheme v2`), R8 full mode + resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`).
- **Measured On:** MuMuPlayer emulator (`127.0.0.1:16448`, model `SM-S9180`, Android `12` / API `32`, `arm64-v8a`, `1440x2560` @ `480 dpi`).
- **Date:** `2026-12-05`
- **Physical Device Status:** OPPO A54 (`CPH2239`, Android `11`, ColorOS `11.1`, `720x1600`) has **not been connected or tested yet**. Emulator results below are reported separately from unverified physical-device acceptance.

## Target Summary

| Metric | Target (`CPH2239`) | MuMuPlayer Release Measurement | Status |
|---|---:|---|---|
| Release APK size | `< 1 MB` | `103,788 bytes` (`~101.4 KB`; 39 archive entries; `classes.dex` = `32,684 bytes`) | **PASS** |
| Idle floating button PSS memory | `< 30 MB` | `60.1–72.2 MB` (`66,417 KB` service-only steady, `73,947 KB` service-only initial, `61,538 KB` after closing SettingsActivity) | **FAIL on emulator** (see root cause below; physical `CPH2239` pending) |
| Settings screen cold start | `< 500 ms` | Median `228.5 ms` (`317`, `246`, `207`, `211 ms` `TotalTime`; `WaitTime` `209–323 ms`) | **PASS on emulator** (`CPH2239` pending) |
| Panel open latency after tap | `< 150 ms` | Render frame time `5–18 ms` (`3` frames, `0` janky, p99 `18 ms` via `dumpsys gfxinfo`); touch-to-glass end-to-end not measured on hardware | **Render `< 150 ms` on emulator** (`CPH2239` pending) |
| Idle CPU usage | `~ 0%` | `0.0%` across 3 `top` samples (2 s interval); `0` wake locks (`dumpsys power`) | **PASS on emulator** (`CPH2239` pending) |

## Raw Measurements (MuMuPlayer `127.0.0.1:16448`)

### 1. APK Size & R8 Shrink Analysis (`android analyze`)

- File: `app/build/outputs/apk/release/app-release.apk`
- Size: `103,788 bytes` (`101.4 KB` / `155,919 bytes` uncompressed across 39 entries)
- `classes.dex`: `32,684 bytes` (`31.92 KB`)
- `resources.arsc`: `8,336 bytes`
- R8 analysis (`AGP 9.0.1`): R8 Enabled = `true`, D8 Enabled = `false`, Full Mode = `true`, Dex Heuristic Obfuscation = `82.76%`. `app/proguard-rules.pro` defines zero custom keep rules, relying solely on default component keep rules generated from `AndroidManifest.xml`.

### 2. Settings Screen Cold Start (`am start -W`)

```text
Run 1: LaunchState: COLD | TotalTime: 317 | WaitTime: 323
Run 2: LaunchState: COLD | TotalTime: 246 | WaitTime: 249
Run 3: LaunchState: COLD | TotalTime: 207 | WaitTime: 209
Run 4: LaunchState: COLD | TotalTime: 211 | WaitTime: 213
```

Median `TotalTime`: `228.5 ms` (range `207–317 ms`).

### 3. Idle Floating Button PSS Memory (`dumpsys meminfo com.tactile.volume`)

Three scenarios were captured after the one-shot fade delay finished:

1. **After opening `SettingsActivity`, enabling Floating Button, and pressing Home (`Activities: 1`, `Views: 64`, `ViewRootImpl: 2`, PID `10385`):**
   - `TOTAL PSS`: `61,538 KB` (`60.1 MB`), `TOTAL RSS`: `137,332 KB`
   - `Native Heap PSS`: `36,620 KB` (`Heap Size`: `56,360 KB`, `Heap Alloc`: `7,578 KB`, `Heap Free`: `45,211 KB`)
   - `Dalvik Heap PSS`: `3,616 KB` (`Heap Size`: `6,768 KB`, `Heap Alloc`: `2,594 KB`)
2. **Service-only (`am start-foreground-service`, `Activities: 0`, `Views: 2`, `ViewRootImpl: 1`, PID `10777`, immediately after 6 s settle):**
   - `TOTAL PSS`: `73,947 KB` (`72.2 MB`), `TOTAL RSS`: `168,216 KB`
   - `Java Heap PSS`: `12,876 KB` (`Dalvik Heap PSS`: `4,130 KB`, `Heap Alloc`: `675 KB`)
   - `Native Heap PSS`: `40,244 KB` (`Heap Size`: `55,860 KB`, `Heap Alloc`: `5,075 KB`, `Heap Free`: `46,203 KB`)
   - `.art mmap PSS`: `9,327 KB`, `.jar/.apk/.so mmap PSS`: `15,466 KB`
3. **Service-only after 10 s uptime (`Activities: 0`, `Views: 2`, `ViewRootImpl: 1`, PID `10777`):**
   - `TOTAL PSS`: `66,417 KB` (`64.9 MB`), `TOTAL RSS`: `161,576 KB`
   - `Native Heap PSS`: `34,416 KB` (`Heap Size`: `56,116 KB`, `Heap Alloc`: `5,143 KB`, `Heap Free`: `46,477 KB`)
   - `Dalvik Heap PSS`: `2,464 KB` (`Heap Size`: `2,214 KB`, `Heap Alloc`: `678 KB`)

#### Root Cause Analysis for `> 30 MB` PSS on MuMuPlayer

- Application object footprint is minimal (`678 KB` Dalvik allocated heap, `2` Views, `1` `ViewRootImpl`, `0` Activities, `0` WebViews).
- Almost the entire `60–72 MB` PSS on the Android 12 `arm64-v8a` `1440x2560` emulator comes from **platform baseline allocations**: `~34–40 MB` `Native Heap` (`~46 MB` unused allocator arena + HWUI/Skia native state alongside only `5.1 MB` allocated) and `~24 MB` of runtime `.art/.jar/.apk/.so` mappings (`14.02 MB` `Skia (OpenGL)` `RenderTarget` GPU scratch is also allocated when hardware-accelerated overlay windows draw).
- Physical **OPPO A54 (`CPH2239`, Android 11, `720x1600`)** has `1/4` the framebuffer pixel count (`720x1600` vs `1440x2560`) and Android 11 zygote/HWUI behavior, so PSS must be measured directly on the physical phone before concluding hardware footprint.

#### Options If OPPO A54 (`CPH2239`) Still Exceeds `30 MB` PSS

1. **Software rendering for idle `FloatingButtonView`:** Remove `WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED` (or use `LAYER_TYPE_SOFTWARE`) on the single small circular overlay icon so the service process avoids initializing a `Skia (OpenGL)` render pipeline and GPU scratch surfaces (`RenderTarget`).
2. **Zero-overlay mode:** Use **Quick Settings Tile (`VolumeTileService`)** (`0 MB` idle RAM, zero background service) or **Persistent Notification** (no `WindowManager` overlay `ViewRootImpl`) if the lowest possible RAM usage is preferred.

### 4. Popup Render Latency & Idle CPU

- **Popup open `dumpsys gfxinfo com.tactile.volume` (`PID 10777`, service-only):**
  - `Total frames rendered`: `3` (`HISTOGRAM`: `5ms=1`, `7ms=1`, `18ms=1`)
  - `Janky frames`: `0 (0.00%)`
  - `50th percentile`: `7 ms` | `90th / 95th / 99th percentile`: `18 ms`
- **Idle CPU (`top -b -n 3 -d 2 -p <pid>`):**
  - Service + background `SettingsActivity` (`PID 10385`): `0.0%`, `0.0%`, `0.0%`
  - Service-only (`PID 10777`): `0.0%`, `0.0%`, `0.0%`
- **Wake locks (`dumpsys power | grep -i tactile`):** None (`0` held wake locks).
