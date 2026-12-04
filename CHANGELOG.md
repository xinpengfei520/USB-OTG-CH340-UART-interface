# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

<!-- Add new entries here. -->

## [2.0.0] - 2026-12-04

First modernized release: Kotlin sources, Gradle 9.9.3, AGP 9.5, AndroidX, and
four-language documentation.

### Breaking changes

- Public API updated for v2:
  - `IUsbPermissionListener.result(boolean)` → `onUsbPermissionResult(granted)`
  - `InitCH340.initCH340()` → `init()`
  - `InitCH340.isIsOpenDeviceCH340()` → `isDeviceOpen()`
  - `InitCH340.getmUsbManager()` → `getUsbManager()`
  - `InitCH340.shutdownThreadPool()` → `shutdown()`
  - `LogUtils.isDebug()` → `LogUtils.setDebug()`
- `DataFormat.HEX` now parses a HEX string (for example `"01 0A FF"`) and sends
  the decoded bytes. Invalid input returns `ERROR_INVALID_HEX` (`-2`).
- `minSdk` raised from 19 to 21.
- The sample app targets `targetSdk = 30` because the closed-source WCH driver
  cannot run with the flags required by newer target SDKs.

See [docs/MIGRATION.md](docs/MIGRATION.md) for the complete migration guide.

### Added

- Kotlin versions of every library and sample class, with `@JvmStatic` on the
  public API for Java interoperability.
- `InitCH340.OnDataReceivedListener` and `setDataListener()` for receiving raw
  bytes from the reader thread.
- `InitCH340.configure()` to change baud rate, data bits, stop bits, parity and
  flow control after the device is open.
- `CH340Util.writeAscii()`, `writeHex()`, `hexStringToByteArray()` and explicit
  error codes (`ERROR_NOT_INITIALIZED`, `ERROR_INVALID_HEX`).
- ViewBinding-based sample UI with a live receive console, connection status and
  a clear button.
- UI translations (English, 简体中文, 日本語, 한국어) and an in-app language
  picker that follows the system language by default.
- Lifecycle-safe USB attach/detach and permission handling in the sample.
- Unit tests for the HEX encoder/decoder.
- Consumer ProGuard rules for apps that enable R8/ProGuard.
- Architecture diagram (`docs/images/architecture.webp`) shown near the top of
  every README.

### Changed

- Build system: Gradle 4.6 → 9.9.3, AGP 3.2.1 → 9.5.3, Groovy DSL → Kotlin DSL
  with a version catalog (`gradle/libs.versions.toml`).
- Kotlin now comes from AGP 9's built-in Kotlin support (2.2.10); the
  `org.jetbrains.kotlin.android` plugin and its catalog entry were removed.
- Dependencies: `com.android.support` → AndroidX; `jcenter()` → `google()` +
  `mavenCentral()`.
- `compileSdk` 27 → 36; Java/Kotlin target 17.
- Reader poll interval reduced from 1000 ms to 100 ms; receive buffer increased
  from 32 to 64 bytes.
- Only the four supported UI languages are packaged; Android 13+ receives a
  generated `LocaleConfig` for per-app language settings.
- The language picker is a globe action in the top-right of the ActionBar.
- README rewritten with badges, feature overview, quick start, API reference,
  FAQ, roadmap and a four-language switcher.
- Documentation reorganized: `.trae/documents/project_dev.md` was replaced by
  `docs/ARCHITECTURE.md` and `docs/ARCHITECTURE.zh-CN.md`.

### Fixed

- HEX writes used the original byte count instead of the encoded length.
- The ActionBar title now follows the in-app language on Android 12 and lower.
- USB receiver registration is now lifecycle-safe and uses `ContextCompat`.
- USB attach/detach broadcasts are handled; the manifest uses separate intent
  filters and declares `android:exported`.
- Device shutdown is idempotent, stops the reader thread and clears device
  state.
- Device lookup no longer leaves a stale `UsbDevice` after a detach.

### Removed

- `jcenter()` and the deprecated Android Support libraries.
- The `org.jetbrains.kotlin.android` plugin (replaced by AGP 9 built-in Kotlin).
- Generated `ExampleUnitTest` / `ExampleInstrumentedTest` boilerplate.
- `.trae/` scratch documentation (content moved into `docs/`).

### Documentation and project

- `CLAUDE.md`, `CONTRIBUTING.md`, `.editorconfig` and `.gitattributes`.
- GitHub Actions CI (build + unit tests + APK artifact), Dependabot, issue
  templates and pull request template.

### Distribution

- Signed `USB-OTG-CH340-UART-interface-v2.0.0.apk` attached to the GitHub
  `v2.0.0` release, with local release signing configured through the
  git-ignored `keystore.properties`.

## [1.0.0] - 2018-03-12

### Added

- Initial release: CH340 USB-to-UART communication over USB OTG without root.
- ASCII and HEX send modes.
- USB device detection and permission handling.
