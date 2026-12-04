# USB-OTG-CH340-UART-interface

**在任意 Android 设备上通过 USB OTG 与 CH340 USB 转串口模块通信 —— 无需 Root。**

[English](README.md) · **简体中文** · [日本語](README.ja.md) · [한국어](README.ko.md)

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
  <img src="docs/images/architecture.webp" alt="架构图：Android 应用 → ch340-library → WCH 驱动 → USB OTG → CH340 → UART 设备" width="100%" />
</p>

<p align="center">
  <sub>Android 应用 → ch340-library → CH34xUARTDriver.jar → USB Host API → CH340 → UART 设备</sub>
</p>

<p align="center">
  <a href="https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest">
    <img src="https://img.shields.io/badge/Download_APK-v2.0.0-success?style=for-the-badge&logo=android&logoColor=white" alt="下载 APK">
  </a>
</p>

---

## 目录

- [为什么选择这个库](#为什么选择这个库)
- [功能特性](#功能特性)
- [架构](#架构)
- [环境要求](#环境要求)
- [安装集成](#安装集成)
- [快速开始](#快速开始)
- [示例应用](#示例应用)
- [硬件连接](#硬件连接)
- [API 参考](#api-参考)
- [项目结构](#项目结构)
- [兼容性与已知限制](#兼容性与已知限制)
- [常见问题](#常见问题)
- [路线图](#路线图)
- [贡献指南](#贡献指南)
- [许可证](#许可证)

## 为什么选择这个库

Android 本身没有串口 API。要与 CH340 通信，通常需要自己编写 USB 控制传输、
处理 USB 权限并轮询端点。本项目基于标准 Android USB Host API 封装了这些工作，
**无需 Root、无需内核模块、无需集成厂商 SDK**。

它可以直接作为 Arduino、ESP32/ESP8266、STM32、传感器、继电器、GPS 模块等
UART 设备的串口通信层。

## 功能特性

- ✅ **无需 Root** —— 完全基于 Android USB Host API
- ✅ **支持 CH340** —— 使用 WCH `CH34xUARTDriver`
- ✅ **USB OTG 感知** —— 启动时枚举设备，并响应插拔
- ✅ **自动权限处理** —— 申请 USB 权限，授权后自动打开
- ✅ **ASCII 与 HEX** —— 发送文本或解析 `01 0A FF` 形式的字节
- ✅ **接收回调** —— 在后台线程收到原始字节
- ✅ **串口可配置** —— 波特率、数据位、停止位、校验位、流控
- ✅ **Kotlin 优先，兼容 Java** —— `@JvmStatic` API，调用方无需使用 Kotlin
- ✅ **现代工具链** —— Kotlin 2.2、AGP 9.5、Gradle 9.9、AndroidX
- ✅ **依赖精简** —— 库模块仅依赖一个二进制驱动 JAR
- ✅ **四语言界面** —— English、简体中文、日本語、한국어，内置语言切换，默认跟随系统

## 架构

```mermaid
graph LR
    A[Android 应用] -->|USB Host API| B[USB OTG]
    B --> C[CH340 模块]
    C -->|TX / RX| D[UART 设备<br/>Arduino · STM32 · 传感器]
```

```mermaid
graph TB
    subgraph App["app — 示例应用"]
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

    subgraph Driver["驱动"]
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

完整的设计、线程模型和权限流程见 [docs/ARCHITECTURE.zh-CN.md](docs/ARCHITECTURE.zh-CN.md)。

## 环境要求

| 项目 | 要求 |
| --- | --- |
| Android | 5.0+（API 21） |
| USB | 支持 USB Host / OTG |
| 芯片 | CH340G、CH340C、CH340N 及兼容模块（VID `0x1A86` / PID `0x7523`） |
| 构建 | JDK 17、Android SDK 36、Gradle 9.9.3 |
| 工具 | 最新稳定版 Android Studio 或 Gradle 命令行 |

## 安装集成

### 方式一：安装预编译 APK

从 [GitHub Releases](https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface/releases/latest)
下载签名 APK，要求 Android 5.0+（API 21）。如果之前安装过 debug 版本，请先卸载，
因为签名不同无法直接覆盖安装。

### 方式二：把库加入你的项目

本库以源码模块形式分发（尚未发布到 Maven Central）。克隆仓库后把模块加入项目：

```bash
git clone https://github.com/xinpengfei520/USB-OTG-CH340-UART-interface.git
```

在根目录 `settings.gradle.kts` 中：

```kotlin
include(":ch340-library")
```

将 `ch340-library` 目录复制到你的仓库（或作为 composite build 引入），然后添加依赖：

```kotlin
// app/build.gradle.kts
dependencies {
    implementation(project(":ch340-library"))
}
```

在 `AndroidManifest.xml` 中声明 USB Host 和 USB 设备过滤器：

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

> `6790` = `0x1A86`，`29987` = `0x7523`。如果开发板返回不同的 PID，
> 请同时修改此文件和 `InitCH340` 中的常量。

## 快速开始

### 1. 初始化

```kotlin
class MainActivity : AppCompatActivity(), InitCH340.IUsbPermissionListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        InitCH340.setListener(this)
        InitCH340.setDataListener { data ->
            // 回调在读取线程，更新界面请切回主线程
            runOnUiThread { /* 更新界面 */ }
        }
        CH340Master.initialize(applicationContext)
    }
}
```

### 2. 申请 USB 权限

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

注册广播接收器，在权限授予后调用 `InitCH340.loadDriver()`：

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

完整且处理了生命周期的实现见
[MainActivity.kt](app/src/main/java/com/xpf/ch340_host/MainActivity.kt)。

### 3. 发送数据

```kotlin
// 文本（UTF-8）
CH340Util.writeAscii("Hello CH340!")

// HEX 数据：支持空格、':'、'-' 和 0x 前缀
CH340Util.writeHex("01 0A FF")

// 可选：设备打开后修改波特率
InitCH340.configure(baudRate = 115200)
```

### 4. 接收数据

```kotlin
InitCH340.setDataListener { data ->
    val hex = CH340Util.bytesToHexString(data)
    Log.i("CH340", "RX: $hex")
}
```

### 5. 释放资源

```kotlin
override fun onDestroy() {
    InitCH340.setDataListener(null)
    InitCH340.setListener(null)
    InitCH340.shutdown()
    super.onDestroy()
}
```

## 示例应用

`app` 模块是一个完整的串口终端：

- 连接状态与接收数据控制台；
- ASCII / HEX 发送模式；
- 清空按钮；
- 自动处理设备插拔；
- 界面多语言并提供应用内切换：English、简体中文、日本語、한국어（默认跟随系统）。

构建：

```bash
./gradlew :app:assembleDebug
```

APK 输出到 `app/build/outputs/apk/debug/app-debug.apk`。

## 硬件连接

```
Android 手机 ──USB OTG──> CH340 模块 ──TX/RX/GND──> UART 设备
```

| CH340 引脚 | 连接到 |
| --- | --- |
| VCC | 3.3V 或 5V（与目标设备一致） |
| GND | GND（必须共地） |
| TXD | 目标设备 **RXD** |
| RXD | 目标设备 **TXD** |

> ⚠️ TX 与 RX 必须交叉连接。不要用 5V 电平直接连接仅支持 3.3V 的设备。

## API 参考

### `CH340Master`

| 方法 | 说明 |
| --- | --- |
| `initialize(context)` | 保存 Application Context 并扫描 CH340 |
| `getAppContext()` | 返回已保存的 Application Context |

### `InitCH340`

| 方法 | 说明 |
| --- | --- |
| `init(context)` | 枚举 USB 设备，有权限时打开 CH340 |
| `loadDriver(context, usbManager)` | 创建并打开厂商驱动 |
| `configure(baudRate, dataBits, stopBits, parity, flowControl)` | 修改串口参数 |
| `setListener(listener)` | 注册 `IUsbPermissionListener` |
| `setDataListener(listener)` | 注册 `OnDataReceivedListener` |
| `getDriver()` | 获取底层 `CH34xUARTDriver` |
| `getUsbManager()` / `getUsbDevice()` | 获取 USB 对象 |
| `isDeviceOpen()` | 设备是否已打开 |
| `shutdown()` | 停止读取线程并关闭设备 |

### `CH340Util`

| 方法 | 说明 |
| --- | --- |
| `writeAscii(text)` | 发送 UTF-8 文本 |
| `writeHex(hex)` | 解析并发送 HEX 字节 |
| `writeData(bytes, format)` | 底层写入，支持 `DataFormat.ASCII/HEX` |
| `bytesToHexString(bytes, size)` | 转为小写 HEX 字符串 |
| `hexStringToByteArray(hex)` | HEX 解析，非法时返回 `null` |
| `ERROR_NOT_INITIALIZED` / `ERROR_INVALID_HEX` | 错误码（`-1` / `-2`） |

### `LogUtils`

| 方法 | 说明 |
| --- | --- |
| `setDebug(enabled)` | 强制开启/关闭日志 |
| `v/d/i/w/e/wtf(tag, message)` | Logcat 封装 |

## 项目结构

```
USB-OTG-CH340-UART-interface/
├── app/                              # 示例应用
│   └── src/main/
│       ├── java/com/xpf/ch340_host/
│       │   ├── MainActivity.kt
│       │   └── MyApplication.kt
│       └── res/
├── ch340-library/                    # 可复用库
│   ├── libs/CH34xUARTDriver.jar      # WCH 驱动（二进制）
│   └── src/main/java/com/xpf/ch340_library/
│       ├── CH340Master.kt
│       ├── driver/InitCH340.kt
│       ├── runnable/ReadDataRunnable.kt
│       ├── utils/CH340Util.kt
│       └── logger/LogUtils.kt
├── docs/
│   ├── ARCHITECTURE.md               # 架构设计（英文）
│   ├── ARCHITECTURE.zh-CN.md         # 架构设计（中文）
│   └── MIGRATION.md                  # v1 → v2 迁移指南
├── gradle/libs.versions.toml         # 版本目录
├── CHANGELOG.md
├── CONTRIBUTING.md
├── CLAUDE.md
└── README.md
```

## 兼容性与已知限制

| 项目 | 状态 |
| --- | --- |
| `compileSdk` | 36 |
| `minSdk` | 21 |
| `targetSdk`（示例） | 30 |
| Kotlin | 2.2.10（AGP 内置） |
| Gradle / AGP | 9.9.3 / 9.5.3 |

**为什么 `targetSdk = 30`？** 内置的 WCH 驱动是闭源二进制，其创建
`PendingIntent`、注册广播的方式不满足 Android 12+ 与 Android 14+ 的强制要求。
提高 `targetSdk` 会导致驱动在运行时崩溃。请保持 `targetSdk <= 30`，或替换为
持续维护的开源驱动 [usb-serial-for-android](https://github.com/mik3y/usb-serial-for-android)。
`compileSdk` 与 `targetSdk` 相互独立，可以继续保持 36。详见
[docs/MIGRATION.md](docs/MIGRATION.md#targetsdk)。

## 常见问题

<details>
<summary><b>识别不到 CH340 模块？</b></summary>

1. 确认手机支持 USB Host / OTG（部分入门机型不支持）。
2. 更换 OTG 转接头或数据线，有些线只能充电。
3. 确认已同意 USB 权限弹窗。
4. 用 `adb shell dumpsys usb` 确认厂商 ID 为 `1a86`。
5. 如果开发板使用其他 PID，请同步修改 `usb_filter.xml` 与 `InitCH340` 常量。
</details>

<details>
<summary><b>已授权但发送不了数据？</b></summary>

- 确认 TX → RX、RX → TX 已交叉。
- 确认双方波特率一致（默认 9600 8N1）。
- 调用 `InitCH340.isDeviceOpen()`，并检查 logcat 中是否有 `Failed to open`。
- WCH 驱动按小块写入，请避免一次发送过大的数据。
</details>

<details>
<summary><b>收到乱码？</b></summary>

通常是波特率不匹配或电平不兼容。请核对目标设备的逻辑电平和串口参数。
</details>

<details>
<summary><b>可以提高到更新的 Android 版本吗？</b></summary>

使用当前内置驱动时不行，原因见上方兼容性说明。项目其余部分
（compileSdk、Kotlin、Gradle、AndroidX）已经是较新版本。
</details>

<details>
<summary><b>可以在没有 Activity 的场景使用吗？</b></summary>

可以。在 Service 或 Application 中初始化、实现权限回调，并在合适的生命周期
注册广播接收器即可；但 USB 权限弹窗仍需由系统基于 Activity 展示。
</details>

## 路线图

- [ ] 发布到 Maven Central / JitPack
- [ ] 用 `usb-serial-for-android` 替换闭源驱动（可支持 targetSdk 36）
- [ ] 增加 Compose 示例
- [ ] 提供基于 `Flow<ByteArray>` 的 API
- [ ] 增加 USB Host 模拟器的仪器测试

## 贡献指南

欢迎任何形式的贡献！请先阅读 [CONTRIBUTING.md](CONTRIBUTING.md)。

1. Fork 本仓库。
2. 创建特性分支：`git checkout -b feat/my-feature`。
3. 使用 [Conventional Commits](https://www.conventionalcommits.org/zh-hans/) 提交：
   `feat: 增加 Flow 接收 API`。
4. 提交 Pull Request，并说明你测试过的硬件型号。

## 作者

**作者：Feifei**（[@xinpengfei520](https://github.com/xinpengfei520)）

## 许可证

```
Copyright (C) 2018-2026 Feifei, USB-OTG-CH340-UART-interface Open Source Project

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```

完整文本见 [LICENSE](LICENSE)。

## 致谢

- [WCH](http://www.wch.cn/) 提供 CH340 芯片与二进制驱动
- [Android USB Host 官方文档](https://developer.android.com/develop/connectivity/usb/host)
- 所有提交 Issue 和 Pull Request 的贡献者

---

如果这个项目对你有帮助，欢迎点一个 ⭐，让更多人发现它。

## Star History

[![Star History Chart](https://api.star-history.com/svg?repos=xinpengfei520/USB-OTG-CH340-UART-interface&type=Date)](https://star-history.com/#xinpengfei520/USB-OTG-CH340-UART-interface&Date)
