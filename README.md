# USB-OTG-CH340-UART-interface

**Talk to CH340 USB-to-UART adapters from any Android device over USB OTG — no root required.**

**English** · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · [한국어](README.ko.md)

[![Version](https://img.shields.io/badge/version-2.0.0-blue.svg)](CHANGELOG.md)
[![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=21)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Gradle](https://img.shields.io/badge/Gradle-9.9.3-02303A.svg?logo=gradle&logoColor=white)](https://gradle.org)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com)
[![Download APK](https://img.shields.io/badge/Download-APK-success.svg?logo=android&logoColor=white)](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest)

[![GitHub stars](https://img.shields.io/github/stars/xinpengfei520/USB-OTG-CH340-UART-interface.svg?style=social)](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/xinpengfei520/USB-OTG-CH340-UART-interface.svg?style=social)](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/network/members)
[![GitHub issues](https://img.shields.io/github/issues/xinpengfei520/USB-OTG-CH340-UART-interface.svg)](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/issues)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

<p align="center">
  <img src="docs/images/architecture.webp" alt="Architecture: Android app → ch340-library → WCH driver → USB OTG → CH340 → UART device" width="100%" />
</p>

<p align="center">
  <sub>Android app → ch340-library → CH34xUARTDriver.jar → USB Host API → CH340 → UART device</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v2.0.0-success?style=for-the-badge&logo=android&logoColor=white" alt="Download the APK">
  </a>
</p>

---

## Table of contents

- [Why this library](#why-this-library)
- [Features](#features)
- [Architecture](#architecture)
- [Requirements](#requirements)
- [Installation](#installation)
- [Quick start](#quick-start)
- [Sample app](#sample-app)
- [Hardware wiring](#hardware-wiring)
- [API reference](#api-reference)
- [Project structure](#project-structure)
- [Compatibility and known limitations](#compatibility-and-known-limitations)
- [FAQ](#faq)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Why this library

Android has no built-in serial port API. Talking to a CH340 adapter normally
means writing USB control-transfer code, handling USB permissions, and polling
endpoints by hand. This project packages that work into a tiny library that
works through the standard Android USB Host API — **no root, no kernel module,
no vendor SDK integration**.

It is used as a drop-in serial layer for Arduino, ESP32/ESP8266, STM32, sensors,
relays, GPS modules, and other UART devices.

## Features

- ✅ **No root** — built entirely on the Android USB Host API
- ✅ **CH340 support** — works with the WCH `CH34xUARTDriver`
- ✅ **USB OTG aware** — enumerates on launch and reacts to attach/detach
- ✅ **Automatic permission handling** — requests access and resumes when granted
- ✅ **ASCII and HEX I/O** — send text or parse `01 0A FF` style payloads
- ✅ **Receive callback** — raw bytes delivered on a background thread
- ✅ **Configurable UART** — baud rate, data bits, stop bits, parity, flow control
- ✅ **Kotlin-first, Java-friendly** — `@JvmStatic` API, no Kotlin requirement for callers
- ✅ **Modern toolchain** — Kotlin 2.2, AGP 9.5, Gradle 9.9, AndroidX
- ✅ **Small dependency footprint** — the library module only depends on the driver JAR
- ✅ **Four UI languages** — English, 简体中文, 日本語, 한국어, with an in-app picker that follows the system by default

## Architecture

```mermaid
graph LR
    A[Android app] -->|USB Host API| B[USB OTG]
    B --> C[CH340 adapter]
    C -->|TX / RX| D[UART device<br/>Arduino · STM32 · sensors]
```

```mermaid
graph TB
    subgraph App["app — sample"]
        MA[MainActivity]
        APP[MyApplication]
    end

    subgraph Lib["ch340-library"]
        M[CH340Master]
        I[InitCH340]
        U[CH340Util]
        R[ReadDataRunnable]
        L[LogUtils]
    end

    subgraph Driver["driver"]
        J[CH34xUARTDriver.jar]
    end

    MA --> M
    MA --> I
    MA --> U
    M --> I
    I --> R
    I --> J
    U --> J
    R --> L
```

Read [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the full design,
threading model, and USB permission flow.

## Requirements

| Item | Requirement |
| --- | --- |
| Android | 5.0+ (API 21) |
| USB | USB Host / OTG support |
| Chip | CH340G, CH340C, CH340N and compatible modules (VID `0x1A86` / PID `0x7523`) |
| Build | JDK 17, Android SDK 36, Gradle 9.9.3 |
| Tooling | Latest stable Android Studio or the Gradle CLI |

## Installation

### Option 1: Install the prebuilt app

Download the signed APK from
[GitHub Releases](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest).
It requires Android 5.0+ (API 21). If you previously installed a debug build,
uninstall it first because the signing keys differ.

### Option 2: Add the library to your project

The library is distributed as a source module (it is not published to Maven
Central). Clone the repository and add the module to your project:

```bash
git clone https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface.git
```

In your root `settings.gradle.kts`:

```kotlin
include(":ch340-library")
```

Copy the `ch340-library` folder into your repository (or add it as a Gradle
composite build), then depend on it:

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":ch340-library"))
}
```

Add the USB host feature and the device filter to `AndroidManifest.xml`:

```xml
<uses-feature
    android:name="android.hardware.usb.host"
    android:required="true" />

<activity android:name=".MainActivity" android:exported="true">
    <intent-filter>
        <action android:name="android.hardware.usb.action.USB_DEVICE_ATTACHED" />
    </intent-filter>
    <meta-data
        android:name="android.hardware.usb.action.USB_DEVICE_ATTACHED"
        android:resource="@xml/usb_filter" />
</activity>
```

`app/src/main/res/xml/usb_filter.xml`:

```xml
<resources>
    <usb-device vendor-id="6790" product-id="29987" />
</resources>
```

> `6790` = `0x1A86`, `29987` = `0x7523`. If your board reports a different
> product ID, update this file and the constants in `InitCH340`.

## Quick start

### 1. Initialize

```kotlin
class MainActivity : AppCompatActivity(), InitCH340.IUsbPermissionListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        InitCH340.setListener(this)
        InitCH340.setDataListener { data ->
            // Called on the reader thread — switch to the main thread for UI.
            runOnUiThread { /* update UI with data */ }
        }
        CH340Master.initialize(applicationContext)
    }
}
```

### 2. Request USB permission

```kotlin
override fun onUsbPermissionResult(granted: Boolean) {
    if (granted) return

    val manager = InitCH340.getUsbManager() ?: return
    val device = InitCH340.getUsbDevice() ?: return
    val intent = PendingIntent.getBroadcast(
        this,
        0,
        Intent(InitCH340.ACTION_USB_PERMISSION),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    manager.requestPermission(device, intent)
}
```

Register a receiver for the result and call `InitCH340.loadDriver()` when the
permission is granted:

```kotlin
private val usbReceiver = object : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == InitCH340.ACTION_USB_PERMISSION &&
            intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
        ) {
            InitCH340.getUsbManager()?.let {
                InitCH340.loadDriver(applicationContext, it)
            }
        }
    }
}
```

See [MainActivity.kt](app/src/main/java/com/xpf/ch340_host/MainActivity.kt) for
the complete lifecycle-safe implementation.

### 3. Send data

```kotlin
// Text (UTF-8)
CH340Util.writeAscii("Hello CH340!")

// HEX payload: spaces, ':', '-' and 0x prefixes are accepted
CH340Util.writeHex("01 0A FF")

// Optional: change the baud rate after the device is open
InitCH340.configure(baudRate = 115200)
```

### 4. Receive data

```kotlin
InitCH340.setDataListener { data ->
    val hex = CH340Util.bytesToHexString(data)
    Log.i("CH340", "RX: $hex")
}
```

### 5. Release

```kotlin
override fun onDestroy() {
    InitCH340.setDataListener(null)
    InitCH340.setListener(null)
    InitCH340.shutdown()
    super.onDestroy()
}
```

## Sample app

The `app` module is a complete serial terminal:

- connection status and received-data console;
- ASCII / HEX send modes;
- clear button;
- automatic attach/detach handling;
- localized UI with an in-app picker: English, 简体中文, 日本語, 한국어 (follows the system by default).

Build it with:

```bash
./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Hardware wiring

```
Android phone ──USB OTG──> CH340 adapter ──TX/RX/GND──> UART device
```

| CH340 pin | Connect to |
| --- | --- |
| VCC | 3.3 V or 5 V (match your device) |
| GND | GND (common ground is required) |
| TXD | Target **RXD** |
| RXD | Target **TXD** |

> ⚠️ TX and RX must be crossed. Never connect 5 V logic to a 3.3 V-only device.

## API reference

### `CH340Master`

| Method | Description |
| --- | --- |
| `initialize(context)` | Store the application context and scan for a CH340 |
| `getAppContext()` | Return the stored application context |

### `InitCH340`

| Method | Description |
| --- | --- |
| `init(context)` | Enumerate USB devices and open the CH340 if permitted |
| `loadDriver(context, usbManager)` | Create and open the vendor driver |
| `configure(baudRate, dataBits, stopBits, parity, flowControl)` | Change UART settings |
| `setListener(listener)` | Register an `IUsbPermissionListener` |
| `setDataListener(listener)` | Register an `OnDataReceivedListener` |
| `getDriver()` | Access the raw `CH34xUARTDriver` |
| `getUsbManager()` / `getUsbDevice()` | Access the enumerated USB objects |
| `isDeviceOpen()` | Whether the port is open |
| `shutdown()` | Stop the reader and close the device |

### `CH340Util`

| Method | Description |
| --- | --- |
| `writeAscii(text)` | Send UTF-8 text |
| `writeHex(hex)` | Decode and send HEX bytes |
| `writeData(bytes, format)` | Low-level write with `DataFormat.ASCII/HEX` |
| `bytesToHexString(bytes, size)` | Lowercase HEX formatter |
| `hexStringToByteArray(hex)` | HEX parser, returns `null` when invalid |
| `ERROR_NOT_INITIALIZED` / `ERROR_INVALID_HEX` | Error codes (`-1` / `-2`) |

### `LogUtils`

| Method | Description |
| --- | --- |
| `setDebug(enabled)` | Force logging on/off |
| `v/d/i/w/e/wtf(tag, message)` | Logcat wrappers |

## Project structure

```
USB-OTG-CH340-UART-interface/
├── app/                              # Sample application
│   └── src/main/
│       ├── java/com/xpf/ch340_host/
│       │   ├── MainActivity.kt
│       │   └── MyApplication.kt
│       └── res/
├── ch340-library/                    # Reusable library
│   ├── libs/CH34xUARTDriver.jar      # WCH driver (binary)
│   └── src/main/java/com/xpf/ch340_library/
│       ├── CH340Master.kt
│       ├── driver/InitCH340.kt
│       ├── runnable/ReadDataRunnable.kt
│       ├── utils/CH340Util.kt
│       └── logger/LogUtils.kt
├── docs/
│   ├── ARCHITECTURE.md               # Design and data flow
│   ├── ARCHITECTURE.zh-CN.md         # 中文架构文档
│   └── MIGRATION.md                  # v1 → v2 migration
├── gradle/libs.versions.toml         # Version catalog
├── CHANGELOG.md
├── CONTRIBUTING.md
├── CLAUDE.md
└── README.md
```

## Compatibility and known limitations

| Area | Status |
| --- | --- |
| `compileSdk` | 36 |
| `minSdk` | 21 |
| `targetSdk` (sample) | 30 |
| Kotlin | 2.2.10 (AGP built-in) |
| Gradle / AGP | 9.9.3 / 9.5.3 |

**Why `targetSdk = 30`?** The bundled WCH driver is closed source and creates
`PendingIntent`s / registers receivers without the flags required by Android 12+
and Android 14+. Raising `targetSdk` makes the driver crash at runtime. Keep
`targetSdk <= 30`, or replace the driver with a maintained open-source
implementation such as [usb-serial-for-android](https://github.com/mik3y/usb-serial-for-android).
`compileSdk` is independent and can stay at 36. Details:
[docs/MIGRATION.md](docs/MIGRATION.md#targetsdk).

## FAQ

<details>
<summary><b>The app does not detect my CH340 adapter.</b></summary>

1. Confirm the phone supports USB Host/OTG (many budget devices do not).
2. Use a working OTG adapter/cable — some cables are charge-only.
3. Check the USB permission dialog was accepted.
4. Verify the product ID: `adb shell dumpsys usb` should show vendor `1a86`.
5. Update `usb_filter.xml` and the constants in `InitCH340` if your board uses
   a different PID.
</details>

<details>
<summary><b>Permission is granted but no data is sent.</b></summary>

- Make sure TX → RX and RX → TX are crossed.
- Confirm both sides use the same baud rate (default 9600 8N1).
- Call `InitCH340.isDeviceOpen()` and check logcat for `Failed to open`.
- Remember that the WCH driver writes in small chunks; keep payloads reasonable.
</details>

<details>
<summary><b>I see garbage characters.</b></summary>

Almost always a baud-rate mismatch or a voltage-level problem. Verify the target
device's logic level and serial settings.
</details>

<details>
<summary><b>Can I target a newer Android version?</b></summary>

Not with the bundled driver. See the compatibility note above. The rest of the
project (compileSdk, Kotlin, Gradle, AndroidX) is already current.
</details>

<details>
<summary><b>Does it work without an Activity?</b></summary>

Yes. Initialize from a Service or Application, implement the permission callback,
and register the receiver wherever it fits your lifecycle. The USB permission
dialog still needs an Activity context to be shown by the system.
</details>

## Roadmap

- [ ] Publish the library to Maven Central / JitPack
- [ ] Replace the closed-source driver with `usb-serial-for-android` (enables targetSdk 36)
- [ ] Add a Compose sample
- [ ] Add flow-based APIs (`Flow<ByteArray>`)
- [ ] Add instrumented tests with a USB host emulator

## Contributing

Contributions are welcome! Please read [CONTRIBUTING.md](CONTRIBUTING.md) first.

1. Fork the repository.
2. Create a feature branch: `git checkout -b feat/my-feature`.
3. Commit with [Conventional Commits](https://www.conventionalcommits.org/):
   `feat: add flow-based receive API`.
4. Open a pull request and describe the hardware you tested with.

## Author

**Author:** Feifei ([@xinpengfei520](https://github.com/xinpengfei520))

## License

```
Copyright (C) 2018-2026 Feifei, USB-OTG-CH340-UART-interface Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

See [LICENSE](LICENSE) for the full text.

## Acknowledgements

- [WCH](http://www.wch.cn/) for the CH340 silicon and binary driver
- [Android USB Host documentation](https://developer.android.com/develop/connectivity/usb/host)
- Everyone who reported issues and sent pull requests

---

If this project helps you, please consider giving it a ⭐ — it helps others find it.

## Star history

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/USB-OTG-CH340-UART-interface&type=Date)](https://star-history.com/#xinpengfei520/USB-OTG-CH340-UART-interface&Date)
