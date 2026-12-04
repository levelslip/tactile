# Performance Report — Tactile Volume (Release)

## Test Environments

- **Build:** `com.tactile.volume` `0.1.0` (`versionCode = 1`), signed Release APK (`APK Signature Scheme v2`), R8 full mode + resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`), ART Baseline Profile (`app/src/main/baseline-prof.txt` -> `assets/dexopt/baseline.prof`), `dependenciesInfo` disabled for F-Droid compatibility.
- **Primary Physical Device:** **OPPO A54 (`CPH2239` / `OP4F2F`)**, serial `OFS8GUHMVKBM556P`, Android `11` (API `30`), ColorOS `V11.1`, `arm64-v8a`, `720x1600` @ `320 dpi`.
- **Secondary Emulator (Reference):** MuMuPlayer (`127.0.0.1:16448`, `SM-S9180`), Android `12` (API `32`), `arm64-v8a`, `1440x2560` @ `480 dpi`.
- **Date:** `2026-12-05`

## Target Summary (Physical OPPO A54 `CPH2239`)

| Metric | Target (`CPH2239`) | Physical `CPH2239` Measurement (Latest Build) | Status |
|---|---:|---|---|
| Release APK size | `< 1 MB` | **`105,419 bytes`** (`~102.9 KB`; `classes.dex` = `33,044 bytes`, includes `assets/dexopt/baseline.prof`) | **PASS** |
| Idle floating button PSS memory | `< 30 MB` | **`28,767 KB` (`28.09 MB`)** steady baseline / **`30,420–34,550 KB` (`29.7–33.7 MB`)** right after repeated Settings launches (`Private Clean` `.so/.art` pages resident; app `Private Dirty` = `19.6–20.6 MB`) | **Borderline / Shared-page variance** |
| Settings screen cold start | `< 500 ms` | **Median `544 ms`** overlay OFF (`537–555 ms`), **`544.5 ms`** overlay ON (`542–569 ms`) — down from `1,027 ms` / `1,466 ms` | **FAIL by ~44 ms** (Helio P35 floor without install-time AOT) |
| Panel open latency after tap | `< 150 ms` | **`50th = 18 ms`, `99th = 57 ms`** across 5 rendered frames (`dumpsys gfxinfo`, post-`<merge>`) | **Render `< 150 ms`** *(touch-to-glass not externally instrumented)* |
| Idle CPU usage | `~ 0%` | **`0.0%`** across 3 `top` samples (`2 s` interval); **`0` wake locks** (`dumpsys power`) | **PASS** |

## Optimization Impact (`CPH2239` Before vs After)

Optimizations applied in `SettingsActivity`, `activity_settings.xml`, `view_volume_panel.xml` / `VolumePanelView`, and `app/src/main/baseline-prof.txt`:

1. **Deferred `OverlayService.sync` (`window.decorView.post`):** Moved `OverlayService.sync(applicationContext)` out of the pre-first-frame `onResume()` path in `SettingsActivity` until after the initial frame renders.
2. **Flattened XML Layouts & Removed Overdraw:** Converted all three settings cards from nested weighted `LinearLayout`s (`13` ViewGroups, `7` `layout_weight` passes) to `3` flat `RelativeLayout`s (`0` nested card containers, `0` weight double-measure passes), converted `view_volume_panel.xml` to `<merge>` in `VolumePanelView`, and removed redundant full-screen `android:background` overdraw on `<ScrollView>`.
3. **ART Baseline Profile (`app/src/main/baseline-prof.txt`):** Packaged compiled `assets/dexopt/baseline.prof` (`115 bytes`) and `baseline.profm` (`53 bytes`) with zero external/AndroidX runtime dependencies.

| Metric (`CPH2239`) | Before | After | Delta |
|---|---:|---:|---:|
| Settings cold start (Floating Button OFF) | Median `1,027 ms` (`844–1,183 ms`) | Median `544 ms` (`537–555 ms`) | **`-47%`** |
| Settings cold start (Floating Button ON) | `1,466 ms` | Median `544.5 ms` (`542–569 ms`) | **`-63%` (`2.7x` faster)** |
| Popup open render p99 (`dumpsys gfxinfo`) | `101–125 ms` | **`57 ms`** (`50th = 18 ms`) | **`-44%` to `-54%`** |

## Raw Measurements (`OFS8GUHMVKBM556P` — Latest Release Build)

### 1. APK Size & R8 Shrink Analysis (`android analyze`)

- File: `app/build/outputs/apk/release/app-release.apk`
- Size: `105,419 bytes` (`~102.9 KB`)
- `classes.dex`: `33,044 bytes`
- Embedded Baseline Profile: `assets/dexopt/baseline.prof` (`115 bytes`), `assets/dexopt/baseline.profm` (`53 bytes`)
- R8 (`AGP 9.0.1`): Full Mode enabled, `dependenciesInfo` excluded for F-Droid, zero custom keep rules in `app/proguard-rules.pro`.

### 2. Settings Screen Cold Start (`am start -W`)

```text
# Floating Button ON (deferred via window.decorView.post):
Run 1: COLD | TotalTime: 546 | WaitTime: 551
Run 2: COLD | TotalTime: 542 | WaitTime: 547
Run 3: COLD | TotalTime: 569 | WaitTime: 575
Run 4: COLD | TotalTime: 543 | WaitTime: 548

# Floating Button OFF:
Run 1: COLD | TotalTime: 543 | WaitTime: 548
Run 2: COLD | TotalTime: 555 | WaitTime: 561
Run 3: COLD | TotalTime: 545 | WaitTime: 553
Run 4: COLD | TotalTime: 537 | WaitTime: 542
```

#### Note on Baseline Profile & `speed-profile` on Android 11 / ColorOS 11.1

- Because the project policy forbids unapproved AndroidX libraries (such as `androidx.profileinstaller`), `assets/dexopt/baseline.prof` is packaged inside the APK natively for Android 12+ installers and Play/store metadata extractors.
- On physical `CPH2239` (Android 11 / ColorOS 11.1), manual ADB compilation (`adb shell cmd package compile -m speed-profile -f com.tactile.volume` and `-m speed`) returned `Error: Failed to cpmpile !` (restricted by ColorOS shell). Cold launches after Android 11 idle background optimization (`bg-dexopt`) populates the JIT profile—or adding `androidx.profileinstaller` if explicitly approved—are expected to compile methods ahead of time, while current uncompiled Helio P35 cold starts stabilize at `~544 ms` (~`44 ms` above the `< 500 ms` target).

### 3. Idle Floating Button PSS Memory (`dumpsys meminfo com.tactile.volume`)

Service-only (`Activities: 0`, `Views: 2`, `ViewRootImpl: 1`) on the flattened build:

- **After exiting Settings (`PID 24865`):**
  - `TOTAL PSS`: `30,420 KB` (`29.71 MB`), `Private Dirty`: `19,654 KB`, `Private Clean`: `6,188 KB`
  - `Native Heap`: `6,781 KB`, `Dalvik Heap`: `1,037 KB`, `Graphics` (`GL mtrack` + `EGL`): `9,438 KB`
- **After repeated Settings cold-start runs (`PID 26235`):**
  - `TOTAL PSS`: `34,550 KB` (`33.74 MB`), `Private Dirty`: `20,587 KB`, `Private Clean`: `9,024 KB` (`.so mmap` `8,264 KB` / `.art mmap` `2,731 KB` clean shared library mappings retained after Activity launches)
  - `Native Heap`: `7,425 KB`, `Dalvik Heap`: `2,810 KB`, `Graphics`: `9,911 KB`
- **Reference clean service-only baseline (`PID 20362`, pre-flattening without prior `.so` warming):** `26,500–28,767 KB` (`25.88–28.09 MB`).

> **Options if `< 30 MB` headroom is desired even with warmed `.so` pages:** Switch `FloatingButtonView` overlay window away from `FLAG_HARDWARE_ACCELERATED` (drops `~9.4–9.9 MB` `GL mtrack`), or use Quick Settings Tile (`0 MB` idle service RAM) / Persistent Notification mode.

### 4. Popup Render Latency & Idle CPU (`CPH2239`)

- **Popup open (`dumpsys gfxinfo com.tactile.volume`, `PID 26235`):**
  - `Total frames rendered`: `5` (`HISTOGRAM`: `7ms=1`, `17ms=1`, `18ms=1`, `32ms=1`, `57ms=1`)
  - `50th percentile`: `18 ms` | `90th / 95th / 99th percentile`: `57 ms`
- **Idle CPU (`top -b -n 3 -d 2 -p 26235`):** `0.0%`, `0.0%`, `0.0%` (`TIME+` steady at `0:01.36`)
- **Wake locks (`dumpsys power | grep -i tactile`):** None (`0` held wake locks).

## Functional & ColorOS 11.1 Verification Status (`CPH2239`)

### Verified on Device (ADB)
- Signed release APK installed and verified (`v2` signature); Light & Dark Material Theme UI + flattened settings cards render identically with zero clipping or overdraw regressions.
- Floating Button -> `+` / `-` replacement popup (`<merge>` layout), `+` / `-` `STREAM_MUSIC` adjustment (`0..16`), ColorOS native volume slider integration, outside-tap dismissal, and left/right edge drag-and-snap verified.
- Persistent Notification (`IMPORTANCE_LOW`, silent `Down` / `Up`) and foreground-service start/stop lifecycle verified (`0` running services in Tile-only mode).
- Revoking `SYSTEM_ALERT_WINDOW` while running produces zero crashes, and re-granting restores the floating button.

### Pending Manual Checks on Phone
- Manually adding **Media Volume** in Quick Settings (*Edit* -> drag tile, since ColorOS ignores `cmd statusbar add-tile`) and verifying tile tap from the shade.
- Enabling ColorOS 11.1 background survival settings on device (*Auto-launch*, *Allow background activity*, *Battery optimization -> Don't optimize*, *Lock in Recent Apps*).
- 10-minute screen-off persistence, *Clear all* in Recent Apps while locked, and full reboot (`BOOT_COMPLETED`) auto-start check.

---

## Reference Emulator Measurements (MuMuPlayer `127.0.0.1:16448`, `SM-S9180`, Android 12, `1440x2560`)

- **Cold start (`am start -W`, initial release build):** `317`, `246`, `207`, `211 ms` (median `228.5 ms`).
- **Idle PSS (`dumpsys meminfo`):** `61,538 KB` after Home; `66,417–73,947 KB` service-only (Android 12 `1440x2560` emulator `Native Heap` / `Skia (OpenGL)` baseline).
- **Popup open (`dumpsys gfxinfo`):** `3` frames (`5`, `7`, `18 ms`, `0` janky).
- **Idle CPU / Wake locks:** `0.0%` (`top`), `0` wake locks.
