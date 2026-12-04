# Migration guide: v1 → v2

Version 2.0.0 modernizes the project (Kotlin, Gradle 9.9.3, AGP 9.5, AndroidX)
and contains source-incompatible API changes. The library package names and the
CH340 driver behavior are unchanged.

## Build changes

| v1 | v2 |
| --- | --- |
| Gradle 4.6, AGP 3.2.1 | Gradle 9.9.3, AGP 9.5.3 (built-in Kotlin) |
| Groovy `build.gradle` | `build.gradle.kts` + `gradle/libs.versions.toml` |
| `jcenter()` | `google()` + `mavenCentral()` |
| `com.android.support:appcompat-v7` | `androidx.appcompat:appcompat` |
| `compileSdk 27`, `targetSdk 27` | `compileSdk 36`, `targetSdk 30` |
| `minSdk 19` | `minSdk 21` |
| Java sources | Kotlin sources (Java callers still supported) |

`compileSdk` and `targetSdk` are independent. See [targetSdk](#targetsdk) before
raising `targetSdk`.

## API changes

| v1 (Java) | v2 (Kotlin / Java) |
| --- | --- |
| `CH340Master.initialize(ctx)` | unchanged |
| `CH340Master.getAppContext()` | unchanged |
| `InitCH340.initCH340(ctx)` | `InitCH340.init(ctx)` |
| `InitCH340.isIsOpenDeviceCH340()` | `InitCH340.isDeviceOpen()` |
| `InitCH340.getmUsbManager()` | `InitCH340.getUsbManager()` |
| `InitCH340.shutdownThreadPool()` | `InitCH340.shutdown()` |
| `InitCH340.getDriver()` | unchanged |
| `IUsbPermissionListener.result(boolean)` | `onUsbPermissionResult(granted: Boolean)` |
| — | `InitCH340.setDataListener(OnDataReceivedListener)` *(new)* |
| — | `InitCH340.configure(baudRate, ...)` *(new)* |
| `CH340Util.writeData(byte[], "ascii")` | `CH340Util.writeAscii(text)` |
| `CH340Util.writeData(byte[], "hex")` | `CH340Util.writeHex("01 0A FF")` |
| `LogUtils.isDebug(boolean)` | `LogUtils.setDebug(boolean)` |

All public library members are annotated with `@JvmStatic`, so Java code can
call the Kotlin objects directly:

```java
CH340Master.initialize(context);
InitCH340.setDataListener(data -> { /* ... */ });
CH340Util.writeHex("01 0A FF");
```

## HEX behavior

In v1, `writeData(data, "hex")` converted the bytes to a HEX *string* and sent
the characters of that string (and used the original byte count as the length).
That was surprising and truncated long payloads.

v2 treats the input as a HEX string and sends the decoded bytes:

```kotlin
CH340Util.writeHex("01 0A FF")   // sends 0x01, 0x0A, 0xFF
```

Invalid input returns `CH340Util.ERROR_INVALID_HEX` (`-2`) instead of `-1`.
Writing before the device is open returns `ERROR_NOT_INITIALIZED` (`-1`).

The deprecated `writeData(byteArray, String)` overload remains for source
compatibility with the new semantics.

## Permission broadcast action

The action used for the USB permission `PendingIntent` is now exposed as
`InitCH340.ACTION_USB_PERMISSION` (previously two private copies of
`"com.linc.USB_PERMISSION"` had to stay in sync). Use the constant in both the
`IntentFilter` and the `PendingIntent`.

## targetSdk

The sample app intentionally stays at `targetSdk = 30`.

The bundled `CH34xUARTDriver.jar` is a closed-source binary from WCH. Its
`OpenDevice()` and `ResumeUsbList()` methods call
`PendingIntent.getBroadcast(..., 0)`, and `ResumeUsbList()` calls the
two-argument `Context.registerReceiver()`. Those calls are rejected at runtime
when the app targets Android 12+ (missing mutability flag) or Android 14+
(missing receiver export flag):

- targetSdk 31+ → `IllegalArgumentException` from `PendingIntent`
- targetSdk 34+ → `SecurityException` from `registerReceiver`

Keep `targetSdk <= 30`, or replace the driver with a maintained implementation
such as [usb-serial-for-android](https://github.com/mik3y/usb-serial-for-android).
`compileSdk` can still be 36.

## Removed boilerplate

The generated `ExampleUnitTest` / `ExampleInstrumentedTest` files were replaced
by real unit tests for the HEX encoder/decoder in
`ch340-library/src/test/.../CH340UtilTest.kt`.
