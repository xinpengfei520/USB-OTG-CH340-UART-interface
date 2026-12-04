# 技术架构

本文档说明项目的模块划分、数据流和关键设计约束，是维护和扩展本项目的参考。

> English version: [ARCHITECTURE.md](ARCHITECTURE.md)

## 1. 总览

项目由两个模块组成：

```
┌──────────────────────────────────────────────────────────┐
│ app                      示例应用（Kotlin）              │
│  MainActivity · MyApplication                            │
├──────────────────────────────────────────────────────────┤
│ ch340-library            可复用库（Kotlin）              │
│  CH340Master · InitCH340 · CH340Util · ReadDataRunnable  │
├──────────────────────────────────────────────────────────┤
│ CH34xUARTDriver.jar      WCH 闭源驱动                    │
├──────────────────────────────────────────────────────────┤
│ Android USB Host API → USB OTG → CH340 → UART 设备       │
└──────────────────────────────────────────────────────────┘
```

```mermaid
graph TB
    A[MainActivity] --> C[CH340Master]
    A --> D[InitCH340]
    A --> E[CH340Util]
    C --> D
    D --> F[ReadDataRunnable]
    D --> H[CH34xUARTDriver.jar]
    E --> H
    F --> G[LogUtils]
    H --> I[USB OTG]
    I --> J[CH340]
    J --> K[UART 设备]
```

## 2. 模块职责

| 层级 | 组件 | 职责 |
| --- | --- | --- |
| 应用层 | `MainActivity` | 界面、USB 权限申请、收发数据展示 |
| 应用层 | `MyApplication` | 可选的全局 Application Context |
| 库层 | `CH340Master` | 库入口，保存 Application Context |
| 库层 | `InitCH340` | 设备发现、权限、驱动生命周期、串口配置 |
| 库层 | `CH340Util` | ASCII/HEX 编解码与串口写入 |
| 库层 | `ReadDataRunnable` | 后台轮询接收数据 |
| 库层 | `LogUtils` | 仅 Debug 生效的日志门面 |
| 驱动层 | `CH34xUARTDriver.jar` | WCH USB 协议实现（二进制、闭源） |

## 3. 公开 API

`CH340Master` 与 `InitCH340` 都是 Kotlin `object`，公开成员带 `@JvmStatic`，
Kotlin 和 Java 均可直接调用：

```kotlin
CH340Master.initialize(context)          // 发现并打开设备
InitCH340.setListener(listener)          // 权限回调
InitCH340.setDataListener(listener)      // 原始字节回调
InitCH340.configure(115200)              // 可选：修改串口参数
CH340Util.writeAscii("hello")
CH340Util.writeHex("01 0A FF")
InitCH340.shutdown()                     // 释放设备
```

需要访问底层驱动时：

```kotlin
val driver = InitCH340.getDriver()   // cn.wch.ch34xuartdriver.CH34xUARTDriver?
```

## 4. 初始化与 USB 权限

```mermaid
stateDiagram-v2
    [*] --> 扫描设备
    扫描设备 --> 未发现设备: 无 VID 0x1A86 / PID 0x7523
    扫描设备 --> 已有权限: hasPermission() == true
    扫描设备 --> 申请权限: hasPermission() == false
    申请权限 --> 已有权限: 用户同意
    申请权限 --> [*]: 用户拒绝
    已有权限 --> 打开驱动: CH34xUARTDriver(...)
    打开驱动 --> 配置串口: ResumeUsbList() == 0 && UartInit()
    配置串口 --> 读取数据: SetConfig(9600, 8, 1, 0, 0)
    读取数据 --> [*]: shutdown() / 拔出设备
```

1. `CH340Master.initialize()` 保存 Application Context，并调用 `InitCH340.init()`。
2. `InitCH340.init()` 遍历 `UsbManager.deviceList`，匹配
   vendor `0x1A86` / product `0x7523`。同样的 ID 也写在
   `app/src/main/res/xml/usb_filter.xml`，系统据此在插入设备时唤起应用。
3. 没有权限时回调 `IUsbPermissionListener.onUsbPermissionResult(false)`，
   示例应用创建带 `FLAG_IMMUTABLE` 的 `PendingIntent` 并调用
   `UsbManager.requestPermission()`。
4. 收到系统广播后调用 `InitCH340.loadDriver()`：创建 `CH34xUARTDriver`，
   检查 `UsbFeatureSupported()`，依次执行 `ResumeUsbList()`、`UartInit()`、
   `SetConfig(9600, 8, 1, 0, 0)`，最后启动读取线程。

## 5. 数据流

### 发送

```mermaid
sequenceDiagram
    participant UI as MainActivity
    participant Util as CH340Util
    participant Drv as CH34xUARTDriver
    participant HW as CH340 / UART

    UI->>Util: writeAscii(text) / writeHex(hex)
    Util->>Util: 校验 / 解码
    Util->>Drv: WriteData(bytes, size)
    Drv->>HW: USB 批量传输
```

`writeAscii` 原样发送 UTF-8 字节；`writeHex` 解析 `"01 0A FF"` 这类字符串
（支持空格、`:`、`-`、`0x` 前缀）后发送解码字节。HEX 非法返回
`ERROR_INVALID_HEX`，设备未打开返回 `ERROR_NOT_INITIALIZED`。

### 接收

```mermaid
sequenceDiagram
    participant HW as CH340 / UART
    participant Drv as CH34xUARTDriver
    participant Task as ReadDataRunnable
    participant App as MainActivity

    loop 设备打开期间，每 100 ms
        Task->>Drv: ReadData(buffer, 64)
        Drv->>HW: 读取 USB 端点
        HW-->>Drv: 字节
        Drv-->>Task: 长度
        Task->>App: OnDataReceivedListener(data)
    end
```

`ReadDataRunnable` 运行在名为 `ch340-reader` 的守护线程上，回调也在该线程触发；
示例应用通过 `runOnUiThread` 切回主线程更新界面。

## 6. 线程模型

| 线程 | 工作 |
| --- | --- |
| 主线程 | 权限申请、按钮交互、接收数据展示 |
| `ch340-reader` | 轮询 `ReadData`、日志格式化、触发回调 |
| 广播主线程 | USB 权限、设备插拔广播 |

同时只有一个读取线程。`InitCH340.shutdown()` 会停止循环、关闭线程池并关闭驱动。
共享字段均使用 `@Volatile`，USB 回调在主线程更新状态，读取线程只读。

## 7. 串口参数

| 参数 | 默认值 | 常量 |
| --- | --- | --- |
| 波特率 | 9600 | `DEFAULT_BAUD_RATE` |
| 数据位 | 8 | `DEFAULT_DATA_BITS` |
| 停止位 | 1 | `DEFAULT_STOP_BITS` |
| 校验位 | 无（0） | `DEFAULT_PARITY` |
| 流控 | 无（0） | `DEFAULT_FLOW_CONTROL` |

设备打开后可调用 `InitCH340.configure(baudRate = 115200)` 修改，参数直接对应
WCH 的 `SetConfig(int, byte, byte, byte, byte)`。

## 8. 错误处理

- 未检测到 CH340 时 `init()` 安静返回，界面显示未连接，不会崩溃。
- `ResumeUsbList()` 的返回值被完整处理（`-1` 打开失败，`0` 成功，其他为未匹配）。
- `ReadData` 抛异常或返回负数时结束读取线程，避免空转。
- `shutdown()` 可重复调用，内部用 `runCatching` 包裹 `CloseDevice()`，
  因此拔出广播与 `Activity.onDestroy()` 可以安全地各调用一次。
- `LogUtils` 仅在 `BuildConfig.DEBUG` 为 true 时输出。

## 9. 构建配置

- Gradle 9.9.3、Android Gradle Plugin 9.5.3、Kotlin 2.2.10（由 AGP 内置 Kotlin 提供，
  不再应用 `kotlin-android` 插件）。
- 使用 Gradle Kotlin DSL + 版本目录 `gradle/libs.versions.toml`。
- `compileSdk = 36`，`minSdk = 21`。
- 示例应用 `targetSdk = 30`：闭源 WCH 驱动创建 `PendingIntent` 和注册广播时
  没有使用 targetSdk 31+/34+ 要求的标志位，调整 `targetSdk` 必须替换或更新驱动，
  详见 [MIGRATION.md](MIGRATION.md#targetsdk)。
- 仅使用 AndroidX，已移除 `com.android.support`。

## 10. 扩展点

- **自定义波特率**：调用 `InitCH340.configure(...)`。
- **多设备**：当前只管理一个设备；可扩展为 `UsbDevice` → `CH34xUARTDriver`
  映射表，并为每个设备启动独立读取线程。
- **协议层**：在 `OnDataReceivedListener` 之上实现帧解析；库只暴露原始字节。
- **日志**：将 `LogUtils` 接入自己的日志/崩溃上报系统。
- **替换驱动**：若 WCH 二进制驱动无法适配未来 Android 版本，可考虑维护活跃的
  开源方案 `usb-serial-for-android`。

## 11. 相关文档

- [MIGRATION.md](MIGRATION.md) — v1 Java API 迁移到 v2 Kotlin API。
- [../CONTRIBUTING.md](../CONTRIBUTING.md) — 贡献流程。
- [../CLAUDE.md](../CLAUDE.md) — 面向 AI 编码代理的仓库说明。
