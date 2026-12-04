# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [2.0.0] - 2026-12-04

### Added

- Kotlin versions of every library and sample class.
- `InitCH340.OnDataReceivedListener` and `setDataListener()` for receiving raw bytes.
- `InitCH340.configure()` to change baud rate, data bits, stop bits, parity and flow control.
- `CH340Util.writeAscii()`, `writeHex()`, `hexStringToByteArray()` and explicit error codes.
- ViewBinding-based sample UI with a live receive console and a clear button.
- UI translations: English, 简体中文, 日本語, 한국어.
- `docs/ARCHITECTURE.md`, `docs/ARCHITECTURE.zh-CN.md` and `docs/MIGRATION.md`.
- Four README variants with a language switcher.
- Architecture diagram (`docs/images/architecture.webp`) displayed near the top of every README.
- `CLAUDE.md`, `CONTRIBUTING.md`, issue/PR templates, Dependabot and GitHub Actions CI.
- Unit tests for the HEX encoder/decoder.

### Changed

- Build system: Gradle 4.6 → 8.13, AGP 3.2.1 → 8.13.2, Groovy DSL → Kotlin DSL + version catalog.
- Dependencies: `com.android.support` → AndroidX; `jcenter()` → `google()` + `mavenCentral()`.
- `compileSdk` 27 → 36; `minSdk` 19 → 21.
- Public API annotated with `@JvmStatic` for Java interop.
- Reader poll interval reduced from 1000 ms to 100 ms; buffer 32 → 64 bytes.
- Sample app keeps `targetSdk = 30` because of the legacy WCH driver (documented in `docs/MIGRATION.md`).

### Fixed

- HEX writes used the original byte count instead of the encoded length.
- USB receiver registration is now lifecycle-safe and uses `ContextCompat` flags.
- USB attach/detach broadcasts are handled; the manifest has separate intent filters.
- Device shutdown is idempotent and stops the reader thread.

### Removed

- `jcenter()` and the deprecated Android Support libraries.
- Generated `ExampleUnitTest` / `ExampleInstrumentedTest` boilerplate.
- `.trae/` scratch documentation (moved into `docs/`).

## [1.0.0] - 2018-03-12

### Added

- Initial release: CH340 USB-to-UART communication over USB OTG without root.
- ASCII and HEX send modes.
- USB device detection and permission handling.
