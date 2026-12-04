# USB-OTG-CH340-UART-interface

**Android デバイスから USB OTG 経由で CH340 USB-シリアルアダプタと通信 — Root 不要。**

[English](README.md) · [简体中文](README.zh-CN.md) · **日本語** · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="アーキテクチャ図：Android アプリ → ch340-library → WCH ドライバ → USB OTG → CH340 → UART デバイス" width="100%" />
</p>

<p align="center">
  <sub>Android アプリ → ch340-library → CH34xUARTDriver.jar → USB Host API → CH340 → UART デバイス</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v2.0.0-success?style=for-the-badge&logo=android&logoColor=white" alt="APK をダウンロード">
  </a>
</p>

---

## 目次

- [このライブラリについて](#このライブラリについて)
- [機能](#機能)
- [アーキテクチャ](#アーキテクチャ)
- [動作環境](#動作環境)
- [インストール](#インストール)
- [クイックスタート](#クイックスタート)
- [サンプルアプリ](#サンプルアプリ)
- [ハードウェア接続](#ハードウェア接続)
- [API リファレンス](#api-リファレンス)
- [プロジェクト構成](#プロジェクト構成)
- [互換性と既知の制限](#互換性と既知の制限)
- [FAQ](#faq)
- [ロードマップ](#ロードマップ)
- [コントリビューション](#コントリビューション)
- [ライセンス](#ライセンス)

## このライブラリについて

Android には標準のシリアルポート API がありません。CH340 と通信するには、
USB 制御転送の実装、USB 権限の処理、エンドポイントのポーリングを自分で行う
必要があります。本プロジェクトはその部分を標準の Android USB Host API 上に
まとめた小さなライブラリです。**Root もカーネルモジュールもベンダー SDK も
不要**です。

Arduino、ESP32/ESP8266、STM32、センサー、リレー、GPS モジュールなどの
UART デバイス向けのシリアル通信レイヤーとしてそのまま利用できます。

## 機能

- ✅ **Root 不要** — Android USB Host API のみで動作
- ✅ **CH340 対応** — WCH `CH34xUARTDriver` を使用
- ✅ **USB OTG 対応** — 起動時のデバイス列挙と着脱イベントに対応
- ✅ **権限の自動処理** — USB 権限を要求し、許可後に自動で接続
- ✅ **ASCII / HEX 送受信** — テキスト送信と `01 0A FF` 形式の解析
- ✅ **受信コールバック** — バックグラウンドスレッドで生バイトを受信
- ✅ **UART 設定変更** — ボーレート、データビット、ストップビット、パリティ、フロー制御
- ✅ **Kotlin ファースト / Java 対応** — `@JvmStatic` API で Java からも利用可能
- ✅ **モダンなツールチェーン** — Kotlin 2.2、AGP 9.5、Gradle 9.9、AndroidX
- ✅ **軽量** — ライブラリモジュールの依存はバイナリドライバ JAR のみ
- ✅ **4 言語 UI** — English、简体中文、日本語、한국어。アプリ内で切り替え可能（既定はシステムに従う）

## アーキテクチャ

```mermaid
graph LR
    A[Android アプリ] -->|USB Host API| B[USB OTG]
    B --> C[CH340 アダプタ]
    C -->|TX / RX| D[UART デバイス<br/>Arduino · STM32 · センサー]
```

```mermaid
graph TB
    subgraph App["app — サンプル"]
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

    subgraph Driver["ドライバ"]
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

設計、スレッドモデル、USB 権限フローの詳細は
[docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) を参照してください。

## 動作環境

| 項目 | 要件 |
| --- | --- |
| Android | 5.0+（API 21） |
| USB | USB Host / OTG 対応 |
| チップ | CH340G、CH340C、CH340N および互換モジュール（VID `0x1A86` / PID `0x7523`） |
| ビルド | JDK 17、Android SDK 36、Gradle 9.9.3 |
| ツール | 最新の安定版 Android Studio または Gradle CLI |

## インストール

### 方法 1: ビルド済み APK をインストール

[GitHub Releases](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest)
から署名済み APK をダウンロードしてください。Android 5.0+（API 21）が必要です。
以前に debug ビルドをインストールしている場合は、署名が異なるため先に
アンインストールしてください。

### 方法 2: ライブラリをプロジェクトに追加

本ライブラリはソースモジュールとして配布されています（Maven Central には
未公開）。リポジトリをクローンし、モジュールをプロジェクトに追加します。

```bash
git clone https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface.git
```

ルートの `settings.gradle.kts`：

```kotlin
include(":ch340-library")
```

`ch340-library` フォルダをリポジトリにコピー（または composite build として
追加）し、依存関係を追加します。

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":ch340-library"))
}
```

`AndroidManifest.xml` に USB Host とデバイスフィルターを追加します。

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

`app/src/main/res/xml/usb_filter.xml`：

```xml
<resources>
    <usb-device vendor-id="6790" product-id="29987" />
</resources>
```

> `6790` = `0x1A86`、`29987` = `0x7523`。ボードが別の PID を返す場合は、
> このファイルと `InitCH340` の定数を更新してください。

## クイックスタート

### 1. 初期化

```kotlin
class MainActivity : AppCompatActivity(), InitCH340.IUsbPermissionListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        InitCH340.setListener(this)
        InitCH340.setDataListener { data ->
            // コールバックは読み取りスレッド。UI 更新はメインスレッドへ
            runOnUiThread { /* UI を更新 */ }
        }
        CH340Master.initialize(applicationContext)
    }
}
```

### 2. USB 権限の要求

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

結果を受け取る BroadcastReceiver を登録し、許可されたら
`InitCH340.loadDriver()` を呼びます。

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

ライフサイクルまで含めた完全な実装は
[MainActivity.kt](app/src/main/java/com/xpf/ch340_host/MainActivity.kt) を参照してください。

### 3. データ送信

```kotlin
// テキスト（UTF-8）
CH340Util.writeAscii("Hello CH340!")

// HEX データ：空白、':'、'-'、0x プレフィックスに対応
CH340Util.writeHex("01 0A FF")

// 任意：デバイス接続後にボーレートを変更
InitCH340.configure(baudRate = 115200)
```

### 4. データ受信

```kotlin
InitCH340.setDataListener { data ->
    val hex = CH340Util.bytesToHexString(data)
    Log.i("CH340", "RX: $hex")
}
```

### 5. 解放

```kotlin
override fun onDestroy() {
    InitCH340.setDataListener(null)
    InitCH340.setListener(null)
    InitCH340.shutdown()
    super.onDestroy()
}
```

## サンプルアプリ

`app` モジュールは完全なシリアルターミナルです。

- 接続状態と受信データコンソール
- ASCII / HEX 送信モード
- クリアボタン
- デバイスの着脱を自動処理
- UI の多言語対応とアプリ内切り替え：English、简体中文、日本語、한국어（既定はシステムに従う）

ビルド：

```bash
./gradlew :app:assembleDebug
```

APK は `app/build/outputs/apk/debug/app-debug.apk` に出力されます。

## ハードウェア接続

```
Android スマートフォン ──USB OTG──> CH340 アダプタ ──TX/RX/GND──> UART デバイス
```

| CH340 ピン | 接続先 |
| --- | --- |
| VCC | 3.3V または 5V（デバイスに合わせる） |
| GND | GND（必ず共通グラウンド） |
| TXD | 相手の **RXD** |
| RXD | 相手の **TXD** |

> ⚠️ TX と RX はクロス接続します。3.3V 専用デバイスに 5V ロジックを
> 接続しないでください。

## API リファレンス

### `CH340Master`

| メソッド | 説明 |
| --- | --- |
| `initialize(context)` | Application Context を保存し、CH340 をスキャン |
| `getAppContext()` | 保存した Application Context を返す |

### `InitCH340`

| メソッド | 説明 |
| --- | --- |
| `init(context)` | USB デバイスを列挙し、権限があれば開く |
| `loadDriver(context, usbManager)` | ベンダードライバを作成して開く |
| `configure(baudRate, dataBits, stopBits, parity, flowControl)` | UART 設定を変更 |
| `setListener(listener)` | `IUsbPermissionListener` を登録 |
| `setDataListener(listener)` | `OnDataReceivedListener` を登録 |
| `getDriver()` | 生の `CH34xUARTDriver` を取得 |
| `getUsbManager()` / `getUsbDevice()` | USB オブジェクトを取得 |
| `isDeviceOpen()` | ポートが開いているか |
| `shutdown()` | 読み取りを停止し、デバイスを閉じる |

### `CH340Util`

| メソッド | 説明 |
| --- | --- |
| `writeAscii(text)` | UTF-8 テキストを送信 |
| `writeHex(hex)` | HEX 文字列をデコードして送信 |
| `writeData(bytes, format)` | `DataFormat.ASCII/HEX` を指定する低レベル送信 |
| `bytesToHexString(bytes, size)` | 小文字 HEX 文字列に変換 |
| `hexStringToByteArray(hex)` | HEX を解析。不正時は `null` |
| `ERROR_NOT_INITIALIZED` / `ERROR_INVALID_HEX` | エラーコード（`-1` / `-2`） |

### `LogUtils`

| メソッド | 説明 |
| --- | --- |
| `setDebug(enabled)` | ログの強制オン/オフ |
| `v/d/i/w/e/wtf(tag, message)` | Logcat ラッパー |

## プロジェクト構成

```
USB-OTG-CH340-UART-interface/
├── app/                              # サンプルアプリ
│   └── src/main/
│       ├── java/com/xpf/ch340_host/
│       │   ├── MainActivity.kt
│       │   └── MyApplication.kt
│       └── res/
├── ch340-library/                    # 再利用可能なライブラリ
│   ├── libs/CH34xUARTDriver.jar      # WCH ドライバ（バイナリ）
│   └── src/main/java/com/xpf/ch340_library/
│       ├── CH340Master.kt
│       ├── driver/InitCH340.kt
│       ├── runnable/ReadDataRunnable.kt
│       ├── utils/CH340Util.kt
│       └── logger/LogUtils.kt
├── docs/
│   ├── ARCHITECTURE.md               # 設計（英語）
│   ├── ARCHITECTURE.zh-CN.md         # 設計（中国語）
│   └── MIGRATION.md                  # v1 → v2 移行ガイド
├── gradle/libs.versions.toml         # バージョンカタログ
├── CHANGELOG.md
├── CONTRIBUTING.md
├── CLAUDE.md
└── README.md
```

## 互換性と既知の制限

| 項目 | 状態 |
| --- | --- |
| `compileSdk` | 36 |
| `minSdk` | 21 |
| `targetSdk`（サンプル） | 30 |
| Kotlin | 2.2.10（AGP 内蔵） |
| Gradle / AGP | 9.9.3 / 9.5.3 |

**なぜ `targetSdk = 30` なのか？** 同梱の WCH ドライバはクローズドソースの
バイナリで、`PendingIntent` の作成と BroadcastReceiver の登録が Android 12+
および Android 14+ の要件を満たしていません。`targetSdk` を上げると実行時に
クラッシュします。`targetSdk <= 30` を維持するか、メンテナンスされている
オープンソース実装
[usb-serial-for-android](https://github.com/mik3y/usb-serial-for-android)
に置き換えてください。`compileSdk` は独立しており 36 のままで問題ありません。
詳細：[docs/MIGRATION.md](docs/MIGRATION.md#targetsdk)。

## FAQ

<details>
<summary><b>CH340 アダプタが認識されない</b></summary>

1. スマートフォンが USB Host / OTG に対応しているか確認してください。
2. OTG アダプタやケーブルを交換してください（充電専用ケーブルは不可）。
3. USB 権限ダイアログを許可したか確認してください。
4. `adb shell dumpsys usb` でベンダー ID が `1a86` か確認してください。
5. 別の PID を使用するボードの場合は、`usb_filter.xml` と `InitCH340` の
   定数を更新してください。
</details>

<details>
<summary><b>権限は許可されたがデータが送れない</b></summary>

- TX → RX、RX → TX がクロス接続されているか確認してください。
- 双方のボーレートが一致しているか確認してください（既定 9600 8N1）。
- `InitCH340.isDeviceOpen()` を確認し、logcat の `Failed to open` を探してください。
- WCH ドライバは小さな単位で書き込みます。大きなデータを一度に送らないでください。
</details>

<details>
<summary><b>文字化けする</b></summary>

ほとんどの場合、ボーレートの不一致か電圧レベルの問題です。接続先の
ロジックレベルとシリアル設定を確認してください。
</details>

<details>
<summary><b>新しい Android バージョンに対応できますか？</b></summary>

同梱ドライバでは対応できません。上記の互換性の注意を参照してください。
compileSdk、Kotlin、Gradle、AndroidX はすでに最新に近い状態です。
</details>

<details>
<summary><b>Activity なしで使えますか？</b></summary>

はい。Service や Application で初期化し、権限コールバックを実装し、
適切なライフサイクルでレシーバーを登録してください。USB 権限ダイアログの
表示自体はシステムが Activity を必要とします。
</details>

## ロードマップ

- [ ] Maven Central / JitPack への公開
- [ ] クローズドソースドライバを `usb-serial-for-android` に置き換え（targetSdk 36 対応）
- [ ] Compose サンプルの追加
- [ ] `Flow<ByteArray>` ベースの API
- [ ] USB Host エミュレーターによる計測テスト

## コントリビューション

コントリビューションを歓迎します。まず
[CONTRIBUTING.md](CONTRIBUTING.md) をお読みください。

1. リポジトリを Fork します。
2. 機能ブランチを作成します：`git checkout -b feat/my-feature`。
3. [Conventional Commits](https://www.conventionalcommits.org/) でコミットします：
   `feat: Flow ベースの受信 API を追加`。
4. Pull Request を作成し、動作確認したハードウェアを記載してください。

## 作者

**作者：Feifei**（[@xinpengfei520](https://github.com/xinpengfei520)）

## ライセンス

```
Copyright (C) 2018-2026 Feifei, USB-OTG-CH340-UART-interface Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

全文は [LICENSE](LICENSE) を参照してください。

## 謝辞

- [WCH](http://www.wch.cn/) — CH340 チップとバイナリドライバ
- [Android USB Host 公式ドキュメント](https://developer.android.com/develop/connectivity/usb/host)
- Issue や Pull Request を送ってくださったすべての貢献者

---

このプロジェクトが役に立ったら、⭐ を付けていただけると嬉しいです。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/USB-OTG-CH340-UART-interface&type=Date)](https://star-history.com/#xinpengfei520/USB-OTG-CH340-UART-interface&Date)
