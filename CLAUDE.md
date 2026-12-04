# CLAUDE.md

Guide for AI coding agents working in this repository. Keep it short, factual,
and up to date with the code.

## Project

Android library + sample app for communicating with CH340/CH341 USB-to-UART
adapters over USB OTG without root. The library wraps the closed-source WCH
`CH34xUARTDriver.jar`; the app is a small serial terminal.

- Language: Kotlin 2.2.10 via AGP 9 built-in Kotlin, Gradle Kotlin DSL
- Build: Gradle 9.9.3, AGP 9.5.3, JDK 17, compileSdk 36, minSdk 21
- Sample app targetSdk: **30** — intentional, do not raise (see Gotchas)
- Artifacts: `:app` (application), `:ch340-library` (Android library)
- Package names: `com.xpf.ch340_host`, `com.xpf.ch340_library`

## Module map

```
app/src/main/java/com/xpf/ch340_host/
  MainActivity.kt      UI, USB permission, send/receive console
  MyApplication.kt     Application context holder
  AppLocale.kt         Per-app language (follows system by default)
ch340-library/src/main/java/com/xpf/ch340_library/
  CH340Master.kt       public entry point, application context
  driver/InitCH340.kt  discovery, permission, driver lifecycle, UART config
  utils/CH340Util.kt   ASCII/HEX encoding, write helpers
  runnable/ReadDataRunnable.kt  100 ms polling loop for RX bytes
  logger/LogUtils.kt   BuildConfig.DEBUG-gated logging
  libs/CH34xUARTDriver.jar  binary WCH driver (do not modify)
```

Supporting docs: `docs/ARCHITECTURE.md` (design), `docs/ARCHITECTURE.zh-CN.md`
(Chinese), `docs/MIGRATION.md` (v1 → v2). READMEs: `README.md` (English, default),
`README.zh-CN.md`, `README.ja.md`, `README.ko.md`.

## Commands

```bash
# Build the sample APK
./gradlew :app:assembleDebug

# Compile + run JVM unit tests
./gradlew test

# Everything CI runs
./gradlew assembleDebug testDebugUnitTest

# Regenerate the Gradle wrapper (only when changing Gradle)
./gradlew wrapper --gradle-version 9.9.3 --distribution-type bin
```

The build needs JDK 17 and an Android SDK with platform 36. Point Gradle at the
SDK with a git-ignored `local.properties`:

```properties
sdk.dir=/path/to/Android/sdk
```

Android Studio's bundled JBR 17+ works; otherwise set `JAVA_HOME` to a JDK 17
installation before running Gradle. There is no emulator/device requirement for
the default build. Instrumented tests are not used.

## Architecture rules

- AGP 9 compiles Kotlin through built-in Kotlin. Do not apply
  `org.jetbrains.kotlin.android` or add a Kotlin Gradle plugin to the version
  catalog; `jvmTarget` follows `compileOptions.targetCompatibility` (17).
- `InitCH340` and `CH340Master` are Kotlin `object`s. Public API members must be
  annotated `@JvmStatic` so Java callers keep working.
- `CH340Util` is a stateless `object`; keep encoding logic pure and unit-testable.
- The reader runs on one daemon thread (`ch340-reader`). Do not add a second
  reader; `shutdown()` must stay idempotent.
- Data callbacks fire on the reader thread. The UI must marshal to the main
  thread (`runOnUiThread`).
- The USB permission action must be shared via
  `InitCH340.ACTION_USB_PERMISSION` in both the `PendingIntent` and the
  `IntentFilter`.
- Device matching is vendor `0x1A86` (6790) / product `0x7523` (29987). It is
  duplicated in `app/src/main/res/xml/usb_filter.xml`; change both together.
- Do not add `jcenter()`. Repositories are `google()` + `mavenCentral()`.
- Use the version catalog (`gradle/libs.versions.toml`) for dependencies.
- AGP 9 uses the new DSL exclusively; legacy APIs such as `kotlinOptions`,
  `applicationVariants` and `resourceConfigurations` are not available.

## Gotchas

1. **targetSdk must stay <= 30.** The WCH JAR calls
   `PendingIntent.getBroadcast(..., 0)` and the two-argument
   `registerReceiver()`. targetSdk 31+ throws from `PendingIntent`; targetSdk 34+
   throws `SecurityException` from `registerReceiver`. Raising targetSdk requires
   replacing the driver (e.g. `usb-serial-for-android`).
2. **Never edit `CH34xUARTDriver.jar`** or decompile/patch vendor bytecode.
   Treat it as an opaque binary and keep it in `consumer-rules.pro`.
3. `compileSdk` and `targetSdk` are independent. compileSdk 36 is fine while
   targetSdk stays 30 (AGP may warn about the expired target SDK; do not "fix"
   it by raising it).
4. `CH340Util.writeHex()` parses a HEX string; it does **not** send the text of
   the string. Keep this behavior and the unit tests in
   `ch340-library/src/test/.../CH340UtilTest.kt`.
5. `getParcelableExtra(String)` is deprecated on API 33+, but the project targets
   30; keep the suppressed legacy call in `MainActivity`.
6. Do not initialize the driver twice. `loadDriver()` returns early when the
   device is already open.
7. When changing public API, update:
   - `README.md`, `README.zh-CN.md`, `README.ja.md`, `README.ko.md` (API tables)
   - `docs/ARCHITECTURE.md` and `docs/ARCHITECTURE.zh-CN.md`
   - `docs/MIGRATION.md` if it breaks v1 compatibility

## Conventions

- Kotlin official style (`kotlin.code.style=official`). 4-space indent.
- One responsibility per object; no dependency injection framework.
- Log through `LogUtils`; no direct `Log.*` in library code.
- Keep user-visible strings in `res/values/strings.xml` (plus `-zh-rCN`, `-ja`,
  `-ko`). No hardcoded UI text. The four language names are marked
  `translatable="false"` because they are shown in their own language.
- Per-app language uses `AppLocale` (`AppCompatDelegate.setApplicationLocales`).
  An empty locale list means "follow system" and is the default; the
  `autoStoreLocales` service in the manifest persists the choice on API < 33.
- Commit messages: Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`).
- The project is Apache-2.0. Keep the license header in the root LICENSE only;
  no per-file headers are required.

## Release signing

- `keystore.properties` (git-ignored) points to
  `keystores/usb-otg-ch340-release.jks`; both files are local-only.
  **Back them up** — losing the key prevents users from updating the app.
- `./gradlew :app:assembleRelease` produces a signed
  `app/build/outputs/apk/release/app-release.apk` when the properties file
  exists. Without it, the release build is unsigned (CI only builds debug).
- Verify with
  `$ANDROID_HOME/build-tools/36.0.0/apksigner verify --print-certs <apk>`.
- Never commit the keystore, `keystore.properties`, or passwords. The
  `.gitignore` covers `*.jks`, `keystore.properties`, and `keystores/`.

## Release checklist

1. Bump `versionCode` / `versionName` in `app/build.gradle.kts`.
2. Add a `CHANGELOG.md` entry (Keep a Changelog format).
3. Run `./gradlew assembleDebug testDebugUnitTest lintDebug` and
   `./gradlew :app:assembleRelease`.
4. Verify the APK signature and SHA-256 checksum.
5. Tag `vX.Y.Z`, publish a GitHub release with the signed APK, and update the
   README download link if needed.
