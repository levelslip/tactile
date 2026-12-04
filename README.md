# Tactile Volume

Lightweight native Android utility (`com.tactile.volume`) to trigger Media volume (`STREAM_MUSIC`) Up / Down steps and open Android's native system volume slider from anywhere without pressing physical hardware buttons.

Designed specifically for **OPPO A54 (`CPH2239`) / Android 11 (ColorOS 11.1)** with **zero third-party runtime dependencies**, **zero AndroidX/Compose bloat**, **zero internet permission**, **zero polling or wake locks**, and a **~101 KB** signed release APK.

## Entry Points

All three entry points use a shared `VolumeController` to adjust `AudioManager.STREAM_MUSIC` (`adjustStreamVolume(..., FLAG_SHOW_UI)`) so Android's built-in volume slider stays native and synchronized:

1. **Floating Button (`FloatingButtonView` + `OverlayService`):**
   - Circular, draggable `TYPE_APPLICATION_OVERLAY` edge button that snaps to the left or right screen edge, remembers its vertical position across restarts and rotations, and fades once to a configurable idle opacity after inactivity (event-driven one-shot delayed callback, zero polling).
   - Tapping the floating button hides the circular button and replaces it at the snapped edge with compact **+** / **-** controls; tapping **+** or **-** triggers `STREAM_MUSIC` Up / Down with Android's native volume UI; tapping outside dismisses the controls and restores the circular button.
2. **Persistent Notification (`NotificationController` + `OverlayService`):**
   - `IMPORTANCE_LOW` silent status-bar notification (`tactile_volume_controls`) with **Down** and **Up** action buttons (`PendingIntent.getForegroundService`) plus tap-to-open Settings.
3. **Quick Settings Tile (`VolumeTileService`):**
   - Opens a centered Up / Down dialog directly from Quick Settings without keeping any foreground service running (`0` persistent background service overhead when both Floating Button and Persistent Notification are off).
   - **Adding the tile on Android 11 / ColorOS 11.1:** Pull down the Quick Settings shade twice, tap the **Edit** (pencil) button, and drag **Media Volume** into your active tiles.

## Settings & Material Theme

- Uses Android's built-in **Material Theme** (`android:Theme.Material.Light.NoActionBar` in Light mode, `android:Theme.Material.NoActionBar` in Dark mode) with native platform `SeekBar`, `Switch`, and Material buttons—keeping the APK tiny without pulling in AndroidX or Material Components libraries.
- Stores all preferences in `SharedPreferences` (`AppPrefs`): entry-point toggles, Start After Reboot (`BootReceiver`), button size (`40–72 dp`), idle opacity (`25–100%`), edge side, and vertical fraction.

## Permissions

Declared in [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml):

- `android.permission.FOREGROUND_SERVICE`: Keeps `OverlayService` alive when Floating Button or Persistent Notification is enabled. Not started in Tile-only mode.
- `android.permission.SYSTEM_ALERT_WINDOW`: Required only when Floating Button is enabled. On Android 11 / ColorOS 11.1, opening Display Over Other Apps opens the full app list—find **Tactile Volume** and allow it.
- `android.permission.RECEIVE_BOOT_COMPLETED`: Allows `BootReceiver` to restore active entry points after reboot when **Start After Reboot** is enabled.

No `INTERNET`, phone, accessibility, root, analytics, ad SDK, or wake lock permissions are used.

## ColorOS 11.1 Setup Checklist (OPPO A54)

ColorOS aggressively terminates background services. To reduce background kills while using Floating Button or Persistent Notification on OPPO A54 (`CPH2239`):

1. Enable **Auto-launch** (*App Info -> Battery usage / App management*).
2. Enable **Allow background activity** (*Battery usage*).
3. Set **Battery optimization -> Don't optimize** (accessible via the **Permissions & Battery** card in Settings).
4. Allow **Display over other apps** (*Permissions & Battery* card in Settings).
5. **Lock Tactile Volume in Recent Apps** (open Recents and lock the app card).

## Toolchain, Build & Signing

Toolchain and Android SDK env vars are pinned in [`mise.toml`](mise.toml) (`temurin-17.0.21.1+2`, `gradle@9.1.0`, `android-cli`, `uv`). For full setup details, see [`docs/SETUP.md`](docs/SETUP.md).

### Unit Tests & Debug Build

```sh
mise run test
mise run build-debug
```

### Release Signing & Release Build

Release builds enable R8 full mode and resource shrinking (`app/build.gradle.kts`). Signing credentials are read from a gitignored `keystore.properties` file in the repository root pointing to a keystore stored outside the repository (e.g., `~/.local/share/tactile-volume/tactile-release.jks`):

```properties
storeFile=/path/to/tactile-release.jks
storePassword=<store-password>
keyAlias=tactile
keyPassword=<key-password>
```

> **Important:** Back up your `.jks` keystore and passwords securely outside this repository. Neither `*.jks` nor `keystore.properties` is tracked by Git.

Build and install the signed release APK:

```sh
mise run build-release
adb -s <serial> install -r app/build/outputs/apk/release/app-release.apk
```

## Performance

See [`docs/performance.md`](docs/performance.md) for measured release metrics, APK breakdown, and physical device verification status.
