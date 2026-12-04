# Architecture

This document describes how the library is structured, how data moves through
it, and which constraints shaped the design. It is the reference for anyone
maintaining or extending the project.

> 中文版本：[ARCHITECTURE.zh-CN.md](ARCHITECTURE.zh-CN.md)

## 1. Overview

The project is a small, two-module Android application:

```
┌──────────────────────────────────────────────────────────┐
│ app                      Sample application (Kotlin)     │
│  MainActivity · MyApplication                            │
├──────────────────────────────────────────────────────────┤
│ ch340-library            Reusable library (Kotlin)       │
│  CH340Master · InitCH340 · CH340Util · ReadDataRunnable  │
├──────────────────────────────────────────────────────────┤
│ CH34xUARTDriver.jar      Closed-source WCH driver        │
├──────────────────────────────────────────────────────────┤
│ Android USB Host API → USB OTG → CH340 → UART device     │
└──────────────────────────────────────────────────────────┘
```

```mermaid
graph TB
    subgraph App["app (sample)"]
        A[MainActivity]
        B[MyApplication]
    end

    subgraph Library["ch340-library"]
        C[CH340Master]
        D[InitCH340]
        E[CH340Util]
        F[ReadDataRunnable]
        G[LogUtils]
    end

    subgraph Driver["driver"]
        H[CH34xUARTDriver.jar]
    end

    subgraph Hardware["hardware"]
        I[USB Host / OTG]
        J[CH340 chip]
        K[UART device]
    end

    A --> C
    A --> D
    A --> E
    C --> D
    D --> F
    D --> H
    E --> H
    F --> G
    H --> I
    I --> J
    J --> K
```

## 2. Module responsibilities

| Layer | Component | Responsibility |
| --- | --- | --- |
| App | `MainActivity` | UI, USB permission request, send/receive display |
| App | `MyApplication` | Optional process-wide application context |
| Library | `CH340Master` | Public entry point; holds the application context |
| Library | `InitCH340` | Device discovery, permission, driver lifecycle, configuration |
| Library | `CH340Util` | ASCII/HEX encoding and serial writes |
| Library | `ReadDataRunnable` | Background poll loop for incoming bytes |
| Library | `LogUtils` | Debug-only logging facade |
| Driver | `CH34xUARTDriver.jar` | WCH USB protocol implementation (binary, closed source) |

## 3. Public API

`CH340Master` is a Kotlin `object` with `@JvmStatic` members, so the same API is
available from Kotlin and Java:

```kotlin
CH340Master.initialize(context)          // discover + open
InitCH340.setListener(listener)          // permission callback
InitCH340.setDataListener(listener)      // raw byte callback
InitCH340.configure(115200)              // optional line settings
CH340Util.writeAscii("hello")
CH340Util.writeHex("01 0A FF")
InitCH340.shutdown()                     // release the device
```

Get the underlying driver only when you need features the wrapper does not
expose:

```kotlin
val driver = InitCH340.getDriver()   // cn.wch.ch34xuartdriver.CH34xUARTDriver?
```

## 4. Initialization and USB permission

```mermaid
stateDiagram-v2
    [*] --> Scan
    Scan --> NoDevice: no VID 0x1A86 / PID 0x7523
    Scan --> HasPermission: UsbManager.hasPermission()
    Scan --> RequestPermission: permission missing
    RequestPermission --> HasPermission: user grants
    RequestPermission --> [*]: user denies
    HasPermission --> OpenDriver: CH34xUARTDriver(...)
    OpenDriver --> Configure: ResumeUsbList() == 0 && UartInit()
    Configure --> Reading: SetConfig(...)
    Reading --> [*]: shutdown() / detach
```

1. `CH340Master.initialize()` stores the application context and delegates to
   `InitCH340.init()`.
2. `InitCH340.init()` enumerates `UsbManager.deviceList` and looks for vendor
   `0x1A86` / product `0x7523`. The values are also declared in
   `app/src/main/res/xml/usb_filter.xml` so that the system can launch the app
   when a matching device is attached.
3. If permission is missing, `IUsbPermissionListener.onUsbPermissionResult(false)`
   is invoked. The sample Activity creates a `PendingIntent` with
   `FLAG_IMMUTABLE` and calls `UsbManager.requestPermission()`.
4. When the system broadcasts the result, `MainActivity` calls
   `InitCH340.loadDriver()`, which constructs `CH34xUARTDriver`, checks
   `UsbFeatureSupported()`, calls `ResumeUsbList()` and `UartInit()`, applies
   `SetConfig(9600, 8, 1, 0, 0)` and starts the reader thread.

## 5. Data flow

### Sending

```mermaid
sequenceDiagram
    participant UI as MainActivity
    participant Util as CH340Util
    participant Drv as CH34xUARTDriver
    participant HW as CH340 / UART

    UI->>Util: writeAscii(text) or writeHex(hex)
    Util->>Util: validate / decode
    Util->>Drv: WriteData(bytes, size)
    Drv->>HW: USB bulk transfer
```

`writeAscii` sends UTF-8 bytes unchanged. `writeHex` decodes a string such as
`"01 0A FF"` (spaces, `:`, `-` and `0x` prefixes are accepted) and sends the
resulting bytes. An invalid HEX string returns `CH340Util.ERROR_INVALID_HEX`;
writing before the device is open returns `ERROR_NOT_INITIALIZED`.

### Receiving

```mermaid
sequenceDiagram
    participant HW as CH340 / UART
    participant Drv as CH34xUARTDriver
    participant Task as ReadDataRunnable
    participant App as MainActivity

    loop every 100 ms while open
        Task->>Drv: ReadData(buffer, 64)
        Drv->>HW: read USB endpoint
        HW-->>Drv: bytes
        Drv-->>Task: length
        Task->>App: OnDataReceivedListener(data)
    end
```

`ReadDataRunnable` runs on a dedicated daemon thread named `ch340-reader`. The
callback is delivered on that background thread; the sample Activity hops to
the main thread with `runOnUiThread` before touching views.

## 6. Threading model

| Thread | Work |
| --- | --- |
| Main / UI | Permission request, button handling, received-data rendering |
| `ch340-reader` | Polling `ReadData`, decoding HEX for logs, delivering callbacks |
| Broadcast main thread | USB permission and attach/detach broadcasts |

Only one reader thread exists at a time. `InitCH340.shutdown()` stops the loop,
shuts the executor down and closes the driver. All shared fields are
`@Volatile`; USB callbacks update state on the main thread while the reader only
reads it.

## 7. Serial configuration

| Parameter | Default | Constant |
| --- | --- | --- |
| Baud rate | 9600 | `InitCH340.DEFAULT_BAUD_RATE` |
| Data bits | 8 | `DEFAULT_DATA_BITS` |
| Stop bits | 1 | `DEFAULT_STOP_BITS` |
| Parity | none (0) | `DEFAULT_PARITY` |
| Flow control | none (0) | `DEFAULT_FLOW_CONTROL` |

Call `InitCH340.configure(baudRate = 115200)` after the device is open to change
settings. The values map directly to the WCH `SetConfig(int, byte, byte, byte,
byte)` signature.

## 8. Error handling

- `InitCH340.init()` returns quietly when no CH340 is connected; the UI shows a
  disconnected status instead of crashing.
- `ResumeUsbList()` result codes are handled explicitly (`-1` = open failure,
  `0` = success, other = no matching device).
- `ReadData` exceptions or negative results stop the reader thread instead of
  spinning.
- `shutdown()` is idempotent and wraps `CloseDevice()` in `runCatching`, so a
  detach broadcast and `Activity.onDestroy()` can both call it safely.
- `LogUtils` writes only when `BuildConfig.DEBUG` is true; release builds stay
  quiet unless `LogUtils.setDebug(true)` is called.

## 9. Build system

- Gradle 9.9.3 (wrapper), Android Gradle Plugin 9.5.3, Kotlin 2.2.10 through
  AGP's built-in Kotlin support (the `kotlin-android` plugin is not applied).
- Gradle Kotlin DSL with a version catalog at `gradle/libs.versions.toml`.
- `compileSdk = 36`, `minSdk = 21`.
- `targetSdk = 30` for the sample app because the closed-source WCH driver
  creates `PendingIntent`s and registers receivers without the flags required by
  targetSdk 31+/34+. Changing `targetSdk` requires replacing or updating the
  driver. See [MIGRATION.md](MIGRATION.md#targetsdk).
- AndroidX only; the legacy `com.android.support` artifacts were removed.

## 10. Extension points

- **Custom baud rate** — call `InitCH340.configure(...)`.
- **Multiple devices** — `InitCH340` currently tracks one device. A multi-device
  manager would keep a map of `UsbDevice` → `CH34xUARTDriver` and one reader per
  device.
- **Protocol layer** — build framing/parsing on top of
  `OnDataReceivedListener`; the library deliberately exposes raw bytes.
- **Logging** — route `LogUtils` to your own logger if you need crash reporting.
- **Driver replacement** — `usb-serial-for-android` is a maintained open-source
  alternative if the WCH binary becomes unusable on future Android versions.

## 11. Related documents

- [MIGRATION.md](MIGRATION.md) — v1 Java API → v2 Kotlin API.
- [../CONTRIBUTING.md](../CONTRIBUTING.md) — contribution workflow.
- [../CLAUDE.md](../CLAUDE.md) — repository guide for AI coding agents.
