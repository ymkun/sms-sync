# SMS Sync Android App 技术方案

## 项目概述

SMS Sync Android App 是一个短信验证码转发应用，用于监听手机收到的短信验证码，并自动转发到电脑端服务器。

## 最终技术方案

### 核心方案：NotificationListenerService

经过多次尝试，最终采用 **NotificationListenerService** 方案监听短信验证码。

#### 方案对比

| 方案 | 优点 | 缺点 | 最终选择 |
|------|------|------|---------|
| ContentObserver | 系统原生支持 | 华为手机权限限制，无法获取最新短信 | ❌ |
| BroadcastReceiver | 实时接收 | 华为手机后台限制，收不到广播 | ❌ |
| **NotificationListenerService** | 监听通知栏，权限要求低 | 需要用户手动授权通知访问 | ✅ |

### 架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    SMS Sync Android App                      │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌─────────────────────┐    ┌─────────────────────┐        │
│  │   短信通知到达       │───▶│ NotificationListener │        │
│  │   (com.android.mms)  │    │   Service            │        │
│  └─────────────────────┘    └──────────┬──────────┘        │
│                                         │                    │
│                                         ▼                    │
│                              ┌─────────────────────┐        │
│                              │ VerificationCode    │        │
│                              │ Parser              │        │
│                              └──────────┬──────────┘        │
│                                         │                    │
│                                         ▼                    │
│                              ┌─────────────────────┐        │
│                              │ SmsForwarder        │        │
│                              │ (后台线程执行)       │        │
│                              └──────────┬──────────┘        │
│                                         │                    │
│                                         ▼                    │
│                              ┌─────────────────────┐        │
│                              │ HTTP POST           │        │
│                              │ /push 端点          │        │
│                              └─────────────────────┘        │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

## 核心组件

### 1. SmsNotificationListener

**文件**: `SmsNotificationListener.kt`

**功能**: 监听系统通知栏，提取短信验证码

**关键实现**:
- 只监听 `com.android.mms` 包的通知
- 使用 `ExecutorService` 在后台线程执行网络请求
- 避免在主线程执行网络操作（否则会抛出 `NetworkOnMainThreadException`）

```kotlin
class SmsNotificationListener : NotificationListenerService() {
    private val executor = Executors.newSingleThreadExecutor()
    
    companion object {
        private const val SMS_PACKAGE = "com.android.mms"
    }
    
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != SMS_PACKAGE) return
        
        // 在后台线程执行网络请求
        executor.execute {
            val forwarder = SmsForwarder(applicationContext)
            forwarder.sendCode(code, sender)
        }
    }
}
```

### 2. VerificationCodeParser

**文件**: `VerificationCodeParser.kt`

**功能**: 从短信内容中提取验证码

**支持的验证码格式**:
- 4-8位数字验证码
- 支持关键字：验证码、动态码、登录码、校验码
- 支持格式：`验证码123456`、`验证码：123456`、`验证码是123456`

**验证码位数范围**: 4-8位

### 3. SmsForwarder

**文件**: `SmsForwarder.kt`

**功能**: 发送验证码到服务器

**请求格式**:
- 方法: POST
- URL: `http://{serverIp}:{serverPort}/push`
- Content-Type: application/json
- 请求体:
```json
{
    "code": "验证码",
    "source": "来源",
    "secret": "密钥"
}
```

### 4. PreferencesManager

**文件**: `PreferencesManager.kt`

**功能**: 管理应用配置

**配置项**:
- `serverIp`: 服务器IP地址
- `serverPort`: 服务器端口（默认8765）
- `secret`: 密钥
- `isServiceEnabled`: 服务是否开启

### 5. DebugLogManager

**文件**: `DebugLogManager.kt`

**功能**: 调试日志管理

**特性**:
- 最多保存100条日志
- 支持复制日志内容
- 支持清空日志

### 6. SmsLogManager

**文件**: `SmsLogManager.kt`

**功能**: 短信日志管理

**特性**:
- 最多保存50条短信记录
- 记录发件人、验证码、时间

### 7. SmsForegroundService

**文件**: `SmsForegroundService.kt`

**功能**: 前台服务，保持应用运行

**特性**:
- 显示常驻通知
- 防止应用被系统杀死

## 权限配置

### AndroidManifest.xml

```xml
<!-- 网络权限 -->
<uses-permission android:name="android.permission.INTERNET" />

<!-- 前台服务权限 -->
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />

<!-- 通知权限 -->
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

<!-- 通知监听权限 -->
<uses-permission android:name="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE" />

<!-- 电池优化豁免 -->
<uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS" />
```

**注意**: 使用 NotificationListenerService 方案**不需要短信权限**（RECEIVE_SMS、READ_SMS）。

### 网络安全配置

**文件**: `res/xml/network_security_config.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        <trust-anchors>
            <certificates src="system" />
        </trust-anchors>
    </base-config>
</network-security-config>
```

**说明**: Android 9+ 默认禁止明文 HTTP 通信，需要配置允许。

## 华为手机特殊设置

华为手机对后台应用有严格限制，需要进行以下设置：

### 1. 通知访问权限

- 设置 → 应用 → SMS Sync → 通知使用权限
  - 开启 SMS Sync 的通知访问权限

### 2. 电池优化

- 设置 → 应用 → SMS Sync → 电池
  - 选择"不限制"

### 3. 启动管理

- 设置 → 应用 → SMS Sync → 启动管理
  - 开启"自动启动"
  - 开启"后台活动"

## 测试用例

### 测试文件清单

| 文件 | 测试内容 | 测试用例数 |
|------|---------|-----------|
| `VerificationCodeParserTest.kt` | 验证码解析 | 24个 |
| `PreferencesManagerTest.kt` | 配置管理 | 14个 |
| `DebugLogManagerTest.kt` | 调试日志 | 7个 |
| `SmsLogManagerTest.kt` | 短信日志 | 7个 |
| `TimeUtilsTest.kt` | 时间计算 | 9个 |

**总计**: 61个测试用例

### 运行测试

```bash
cd /Users/mingkun/claude_project/sms-sync/android-app
./gradlew testDebugUnitTest
```

## 遇到的问题及解决方案

### 问题1: 无法获取最新短信

**原因**: 华为手机对 ContentObserver 和 BroadcastReceiver 有权限限制

**解决方案**: 使用 NotificationListenerService 监听通知栏

### 问题2: NetworkOnMainThreadException

**原因**: 在主线程执行网络请求

**解决方案**: 使用 ExecutorService 在后台线程执行网络请求

```kotlin
private val executor = Executors.newSingleThreadExecutor()

executor.execute {
    // 网络请求代码
}
```

### 问题3: CLEARTEXT communication not permitted

**原因**: Android 9+ 默认禁止明文 HTTP 通信

**解决方案**: 添加网络安全配置

```xml
<network-security-config>
    <base-config cleartextTrafficPermitted="true">
        ...
    </base-config>
</network-security-config>
```

### 问题4: 验证码位数限制

**原因**: 正则表达式 `\d{4,8}` 会匹配前8位数字

**解决方案**: 使用 `(?!\d)` 断言确保不匹配更多数字，或使用边界检查

## 项目结构

```
android-app/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/smssync/app/
│   │   │   │   ├── MainActivity.kt           # 主界面
│   │   │   │   ├── SmsNotificationListener.kt # 通知监听服务
│   │   │   │   ├── SmsForwarder.kt           # 验证码转发
│   │   │   │   ├── VerificationCodeParser.kt # 验证码解析
│   │   │   │   ├── PreferencesManager.kt     # 配置管理
│   │   │   │   ├── DebugLogManager.kt        # 调试日志
│   │   │   │   ├── SmsLogManager.kt          # 短信日志
│   │   │   │   └── SmsForegroundService.kt   # 前台服务
│   │   │   ├── res/
│   │   │   │   └── xml/
│   │   │   │       └── network_security_config.xml
│   │   │   └── AndroidManifest.xml
│   │   └── test/java/com/smssync/app/
│   │       ├── VerificationCodeParserTest.kt
│   │       ├── PreferencesManagerTest.kt
│   │       ├── DebugLogManagerTest.kt
│   │       ├── SmsLogManagerTest.kt
│   │       └── TimeUtilsTest.kt
│   └── build.gradle
└── ...
```

## 使用说明

### 1. 编译安装

1. 使用 Android Studio 打开项目
2. Build → Build APK
3. 安装到手机

### 2. 配置应用

1. 打开 SMS Sync 应用
2. 授予通知访问权限
3. 配置服务器信息：
   - 服务器IP: 电脑的IP地址
   - 端口: 8765
   - 密钥: 与服务端一致
4. 开启服务

### 3. 启动服务端

```bash
cd /Users/mingkun/claude_project/sms-sync/server
go run main.go -secret test123
```

### 4. 测试

发送测试短信到手机，验证码会自动转发到电脑。

## 版本信息

- 最低 SDK: Android 7.0 (API 24)
- 目标 SDK: Android 14 (API 34)
- Kotlin 版本: 1.9.0
- OkHttp 版本: 4.12.0
