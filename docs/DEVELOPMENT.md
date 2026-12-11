# Development Guide

Technical build, signing, CI/release, and F-Droid notes for contributors.

## Tech Stack & Constraints

- **Stack:** Native Android Kotlin + View/XML (no Jetpack Compose, no AndroidX, zero runtime third-party dependencies).
- **SDK:** `minSdk = 30`, `targetSdk = 30`, `compileSdk = 37`.
- **Storage:** `SharedPreferences` only (`AppPrefs`).
- **Toolchain:** Managed via [`mise.toml`](../mise.toml) (`temurin-17.0.21.1+2`, `gradle@9.9.3`, `android-cli`, `uv`). See [`docs/SETUP.md`](SETUP.md) for environment setup.

## Build & Test Commands

```sh
mise run test
mise run build-debug
mise run build-release
```

Install onto a connected device:

```sh
adb -s <serial> install -r app/build/outputs/apk/release/app-release.apk
```

## Release Signing

Release builds enable R8 full mode, resource shrinking, and ART Baseline Profile packaging (`app/src/main/baseline-prof.txt`), with `dependenciesInfo` excluded (`includeInApk = false`) for FOSS compatibility.

Local release signing reads a gitignored `keystore.properties` file in the repository root pointing to a keystore outside Git (when omitted, Gradle produces an unsigned release APK cleanly):

```properties
storeFile=/path/to/tactile-release.jks
storePassword=<store-password>
keyAlias=tactile
keyPassword=<key-password>
```

## Branch, CI & Release Automation

- **Branches:** Development happens on `dev`; `master` is protected (Pull Requests required, `CI Check` required, force pushes and deletion disabled).
- **CI ([`.github/workflows/ci.yml`](../.github/workflows/ci.yml)):** Runs `testDebugUnitTest`, `assembleDebug`, and `assembleRelease` on pushes to `dev` and PRs targeting `master`.
- **Release Please ([`.github/workflows/release.yml`](../.github/workflows/release.yml)):** Runs on merges into `master` (`googleapis/release-please-action@v4` with `release-please-config.json` and `.release-please-manifest.json`), updates `CHANGELOG.md` and `versionName`, increments `versionCode`, creates `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`, posts `CI Check`, and attaches the signed APK on GitHub Releases once the Release PR is merged (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- Documentation-only commits (`docs:`) do not trigger a new Release PR.

## F-Droid Metadata (`fdroiddata`)

Upstream Fastlane metadata is maintained in [`fastlane/metadata/android/en-US/`](../fastlane/metadata/android/en-US/). Reference `metadata/com.tactile.volume.yml` recipe for `fdroid/fdroiddata`:

```yaml
Categories:
  - System
License: MIT
AuthorName: levelslip
SourceCode: https://github.com/levelslip/tactile
IssueTracker: https://github.com/levelslip/tactile/issues

RepoType: git
Repo: https://github.com/levelslip/tactile.git

Builds:
  - versionName: 0.1.0
    versionCode: 1
    commit: v0.1.0
    subdir: app
    gradle:
      - yes

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 0.1.0
CurrentVersionCode: 1
```
