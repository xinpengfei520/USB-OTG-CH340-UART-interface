# USB-OTG-CH340-UART-interface

**Android 기기에서 USB OTG로 CH340 USB-시리얼 어댑터와 통신 — Root 불필요.**

[English](README.md) · [简体中文](README.zh-CN.md) · [日本語](README.ja.md) · **한국어**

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
  <img src="docs/images/architecture.webp" alt="아키텍처 다이어그램: Android 앱 → ch340-library → WCH 드라이버 → USB OTG → CH340 → UART 장치" width="100%" />
</p>

<p align="center">
  <sub>Android 앱 → ch340-library → CH34xUARTDriver.jar → USB Host API → CH340 → UART 장치</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v2.0.0-success?style=for-the-badge&logo=android&logoColor=white" alt="APK 다운로드">
  </a>
</p>

---

## 목차

- [이 라이브러리 소개](#이-라이브러리-소개)
- [기능](#기능)
- [아키텍처](#아키텍처)
- [요구 사항](#요구-사항)
- [설치](#설치)
- [빠른 시작](#빠른-시작)
- [샘플 앱](#샘플-앱)
- [하드웨어 연결](#하드웨어-연결)
- [API 레퍼런스](#api-레퍼런스)
- [프로젝트 구조](#프로젝트-구조)
- [호환성 및 알려진 제한](#호환성-및-알려진-제한)
- [FAQ](#faq)
- [로드맵](#로드맵)
- [기여하기](#기여하기)
- [라이선스](#라이선스)

## 이 라이브러리 소개

Android에는 기본 시리얼 포트 API가 없습니다. CH340과 통신하려면 USB 제어 전송
코드를 작성하고, USB 권한을 처리하고, 엔드포인트를 직접 폴링해야 합니다. 이
프로젝트는 그 작업을 표준 Android USB Host API 위에 작은 라이브러리로 묶었습니다.
**Root, 커널 모듈, 벤더 SDK 연동이 모두 필요 없습니다.**

Arduino, ESP32/ESP8266, STM32, 센서, 릴레이, GPS 모듈 등 UART 장치를 위한
시리얼 통신 계층으로 바로 사용할 수 있습니다.

## 기능

- ✅ **Root 불필요** — Android USB Host API만 사용
- ✅ **CH340 지원** — WCH `CH34xUARTDriver` 사용
- ✅ **USB OTG 대응** — 시작 시 장치 열거, 연결/해제 이벤트 처리
- ✅ **권한 자동 처리** — USB 권한 요청 후 승인 시 자동 연결
- ✅ **ASCII / HEX 송수신** — 텍스트 전송 및 `01 0A FF` 형식 파싱
- ✅ **수신 콜백** — 백그라운드 스레드에서 원시 바이트 수신
- ✅ **UART 설정 변경** — 보레이트, 데이터 비트, 정지 비트, 패리티, 흐름 제어
- ✅ **Kotlin 우선, Java 호환** — `@JvmStatic` API로 Java에서도 사용 가능
- ✅ **최신 툴체인** — Kotlin 2.2, AGP 9.5, Gradle 9.9, AndroidX
- ✅ **가벼운 의존성** — 라이브러리 모듈은 바이너리 드라이버 JAR에만 의존
- ✅ **4개 언어 UI** — English, 简体中文, 日本語, 한국어, 앱 내 전환 지원(기본값: 시스템 설정 따르기)

## 아키텍처

```mermaid
graph LR
    A[Android 앱] -->|USB Host API| B[USB OTG]
    B --> C[CH340 어댑터]
    C -->|TX / RX| D[UART 장치<br/>Arduino · STM32 · 센서]
```

```mermaid
graph TB
    subgraph App["app — 샘플"]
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

    subgraph Driver["드라이버"]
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

설계, 스레드 모델, USB 권한 흐름은
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)에서 확인하세요.

## 요구 사항

| 항목 | 요구 사항 |
| --- | --- |
| Android | 5.0+ (API 21) |
| USB | USB Host / OTG 지원 |
| 칩 | CH340G, CH340C, CH340N 및 호환 모듈 (VID `0x1A86` / PID `0x7523`) |
| 빌드 | JDK 17, Android SDK 36, Gradle 9.9.3 |
| 도구 | 최신 안정 버전 Android Studio 또는 Gradle CLI |

## 설치

### 방법 1: 빌드된 APK 설치

[GitHub Releases](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest)
에서 서명된 APK를 다운로드하세요. Android 5.0+(API 21) 이상이 필요합니다.
이전에 debug 빌드를 설치했다면 서명이 달라 덮어쓸 수 없으므로 먼저
제거하세요.

### 방법 2: 라이브러리를 프로젝트에 추가

이 라이브러리는 소스 모듈로 배포됩니다(Maven Central에 게시되지 않음).
저장소를 클론한 뒤 모듈을 프로젝트에 추가하세요.

```bash
git clone https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface.git
```

루트 `settings.gradle.kts`:

```kotlin
include(":ch340-library")
```

`ch340-library` 폴더를 저장소에 복사하거나 composite build로 추가한 뒤
의존성을 선언합니다.

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":ch340-library"))
}
```

`AndroidManifest.xml`에 USB Host와 장치 필터를 추가합니다.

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

> `6790` = `0x1A86`, `29987` = `0x7523`. 보드가 다른 PID를 사용한다면 이 파일과
> `InitCH340`의 상수를 함께 수정하세요.

## 빠른 시작

### 1. 초기화

```kotlin
class MainActivity : AppCompatActivity(), InitCH340.IUsbPermissionListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        InitCH340.setListener(this)
        InitCH340.setDataListener { data ->
            // 콜백은 읽기 스레드에서 실행됩니다. UI는 메인 스레드로 전환하세요.
            runOnUiThread { /* UI 업데이트 */ }
        }
        CH340Master.initialize(applicationContext)
    }
}
```

### 2. USB 권한 요청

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

결과를 받는 BroadcastReceiver를 등록하고, 권한이 승인되면
`InitCH340.loadDriver()`를 호출합니다.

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

생명주기까지 처리한 전체 구현은
[MainActivity.kt](app/src/main/java/com/xpf/ch340_host/MainActivity.kt)를 참고하세요.

### 3. 데이터 전송

```kotlin
// 텍스트 (UTF-8)
CH340Util.writeAscii("Hello CH340!")

// HEX 데이터: 공백, ':', '-', 0x 접두사 지원
CH340Util.writeHex("01 0A FF")

// 선택: 장치 연결 후 보레이트 변경
InitCH340.configure(baudRate = 115200)
```

### 4. 데이터 수신

```kotlin
InitCH340.setDataListener { data ->
    val hex = CH340Util.bytesToHexString(data)
    Log.i("CH340", "RX: $hex")
}
```

### 5. 리소스 해제

```kotlin
override fun onDestroy() {
    InitCH340.setDataListener(null)
    InitCH340.setListener(null)
    InitCH340.shutdown()
    super.onDestroy()
}
```

## 샘플 앱

`app` 모듈은 완전한 시리얼 터미널입니다.

- 연결 상태 및 수신 데이터 콘솔
- ASCII / HEX 전송 모드
- 지우기 버튼
- 장치 연결/해제 자동 처리
- 앱 내 전환이 가능한 다국어 UI: English, 简体中文, 日本語, 한국어 (기본값: 시스템 설정 따르기)

빌드:

```bash
./gradlew :app:assembleDebug
```

APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다.

## 하드웨어 연결

```
Android 스마트폰 ──USB OTG──> CH340 어댑터 ──TX/RX/GND──> UART 장치
```

| CH340 핀 | 연결 대상 |
| --- | --- |
| VCC | 3.3V 또는 5V (장치와 동일하게) |
| GND | GND (반드시 공통 접지) |
| TXD | 대상 장치의 **RXD** |
| RXD | 대상 장치의 **TXD** |

> ⚠️ TX와 RX는 교차 연결해야 합니다. 3.3V 전용 장치에 5V 로직을 연결하지 마세요.

## API 레퍼런스

### `CH340Master`

| 메서드 | 설명 |
| --- | --- |
| `initialize(context)` | Application Context 저장 후 CH340 스캔 |
| `getAppContext()` | 저장된 Application Context 반환 |

### `InitCH340`

| 메서드 | 설명 |
| --- | --- |
| `init(context)` | USB 장치를 열거하고 권한이 있으면 연결 |
| `loadDriver(context, usbManager)` | 벤더 드라이버 생성 및 연결 |
| `configure(baudRate, dataBits, stopBits, parity, flowControl)` | UART 설정 변경 |
| `setListener(listener)` | `IUsbPermissionListener` 등록 |
| `setDataListener(listener)` | `OnDataReceivedListener` 등록 |
| `getDriver()` | 원시 `CH34xUARTDriver` 접근 |
| `getUsbManager()` / `getUsbDevice()` | USB 객체 접근 |
| `isDeviceOpen()` | 포트 연결 여부 |
| `shutdown()` | 읽기 중지 및 장치 닫기 |

### `CH340Util`

| 메서드 | 설명 |
| --- | --- |
| `writeAscii(text)` | UTF-8 텍스트 전송 |
| `writeHex(hex)` | HEX 문자열을 디코딩하여 전송 |
| `writeData(bytes, format)` | `DataFormat.ASCII/HEX` 저수준 전송 |
| `bytesToHexString(bytes, size)` | 소문자 HEX 문자열로 변환 |
| `hexStringToByteArray(hex)` | HEX 파싱, 잘못된 경우 `null` |
| `ERROR_NOT_INITIALIZED` / `ERROR_INVALID_HEX` | 오류 코드 (`-1` / `-2`) |

### `LogUtils`

| 메서드 | 설명 |
| --- | --- |
| `setDebug(enabled)` | 로그 강제 켜기/끄기 |
| `v/d/i/w/e/wtf(tag, message)` | Logcat 래퍼 |

## 프로젝트 구조

```
USB-OTG-CH340-UART-interface/
├── app/                              # 샘플 앱
│   └── src/main/
│       ├── java/com/xpf/ch340_host/
│       │   ├── MainActivity.kt
│       │   └── MyApplication.kt
│       └── res/
├── ch340-library/                    # 재사용 라이브러리
│   ├── libs/CH34xUARTDriver.jar      # WCH 드라이버 (바이너리)
│   └── src/main/java/com/xpf/ch340_library/
│       ├── CH340Master.kt
│       ├── driver/InitCH340.kt
│       ├── runnable/ReadDataRunnable.kt
│       ├── utils/CH340Util.kt
│       └── logger/LogUtils.kt
├── docs/
│   ├── ARCHITECTURE.md               # 설계 (영어)
│   ├── ARCHITECTURE.zh-CN.md         # 설계 (중국어)
│   └── MIGRATION.md                  # v1 → v2 마이그레이션
├── gradle/libs.versions.toml         # 버전 카탈로그
├── CHANGELOG.md
├── CONTRIBUTING.md
├── CLAUDE.md
└── README.md
```

## 호환성 및 알려진 제한

| 항목 | 상태 |
| --- | --- |
| `compileSdk` | 36 |
| `minSdk` | 21 |
| `targetSdk` (샘플) | 30 |
| Kotlin | 2.2.10 (AGP 내장) |
| Gradle / AGP | 9.9.3 / 9.5.3 |

**`targetSdk = 30`인 이유:** 포함된 WCH 드라이버는 클로즈드소스 바이너리이며,
`PendingIntent` 생성과 BroadcastReceiver 등록이 Android 12+ 및 Android 14+의
필수 요구 사항을 충족하지 않습니다. `targetSdk`를 올리면 런타임에 충돌합니다.
`targetSdk <= 30`을 유지하거나, 유지보수되는 오픈소스 구현인
[usb-serial-for-android](https://github.com/mik3y/usb-serial-for-android)로
교체하세요. `compileSdk`는 독립적이므로 36을 유지해도 됩니다. 자세한 내용:
[docs/MIGRATION.md](docs/MIGRATION.md#targetsdk).

## FAQ

<details>
<summary><b>CH340 어댑터가 인식되지 않습니다</b></summary>

1. 스마트폰이 USB Host / OTG를 지원하는지 확인하세요.
2. OTG 어댑터나 케이블을 교체해 보세요(충전 전용 케이블은 사용할 수 없음).
3. USB 권한 대화상자를 허용했는지 확인하세요.
4. `adb shell dumpsys usb`에서 벤더 ID가 `1a86`인지 확인하세요.
5. 다른 PID를 사용하는 보드라면 `usb_filter.xml`과 `InitCH340` 상수를 수정하세요.
</details>

<details>
<summary><b>권한은 허용했는데 데이터가 전송되지 않습니다</b></summary>

- TX → RX, RX → TX가 교차 연결되었는지 확인하세요.
- 양쪽 보레이트가 같은지 확인하세요(기본 9600 8N1).
- `InitCH340.isDeviceOpen()`을 확인하고 logcat에서 `Failed to open`을 찾으세요.
- WCH 드라이버는 작은 단위로 쓰기하므로 한 번에 큰 데이터를 보내지 마세요.
</details>

<details>
<summary><b>문자가 깨집니다</b></summary>

대부분 보레이트 불일치 또는 전압 레벨 문제입니다. 대상 장치의 로직 레벨과
시리얼 설정을 확인하세요.
</details>

<details>
<summary><b>최신 Android 버전을 지원할 수 있나요?</b></summary>

포함된 드라이버로는 불가능합니다. 위의 호환성 설명을 참고하세요. compileSdk,
Kotlin, Gradle, AndroidX는 이미 최신에 가깝습니다.
</details>

<details>
<summary><b>Activity 없이 사용할 수 있나요?</b></summary>

네. Service나 Application에서 초기화하고 권한 콜백을 구현한 뒤 적절한 생명주기에
리시버를 등록하면 됩니다. 다만 USB 권한 대화상자 자체는 시스템이 Activity를
필요로 합니다.
</details>

## 로드맵

- [ ] Maven Central / JitPack 게시
- [ ] 클로즈드소스 드라이버를 `usb-serial-for-android`로 교체(targetSdk 36 지원)
- [ ] Compose 샘플 추가
- [ ] `Flow<ByteArray>` 기반 API
- [ ] USB Host 에뮬레이터 기반 계측 테스트

## 기여하기

기여를 환영합니다. 먼저 [CONTRIBUTING.md](CONTRIBUTING.md)를 읽어 주세요.

1. 저장소를 Fork합니다.
2. 기능 브랜치를 만듭니다: `git checkout -b feat/my-feature`.
3. [Conventional Commits](https://www.conventionalcommits.org/)로 커밋합니다:
   `feat: Flow 기반 수신 API 추가`.
4. Pull Request를 생성하고 테스트한 하드웨어를 적어 주세요.

## 작성자

**작성자:** Feifei ([@xinpengfei520](https://github.com/xinpengfei520))

## 라이선스

```
Copyright (C) 2018-2026 Feifei, USB-OTG-CH340-UART-interface Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

전체 내용은 [LICENSE](LICENSE)를 참고하세요.

## 감사의 글

- [WCH](http://www.wch.cn/) — CH340 칩과 바이너리 드라이버 제공
- [Android USB Host 공식 문서](https://developer.android.com/develop/connectivity/usb/host)
- 이슈와 Pull Request를 보내 주신 모든 기여자

---

이 프로젝트가 도움이 되었다면 ⭐를 눌러 주세요.

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/USB-OTG-CH340-UART-interface&type=Date)](https://star-history.com/#xinpengfei520/USB-OTG-CH340-UART-interface&type=Date)
