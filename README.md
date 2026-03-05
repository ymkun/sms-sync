# SMS Sync - 局域网验证码同步工具

将手机收到的验证码自动同步到 Mac/PC，电脑自动弹通知并复制到剪贴板。

## 功能特性

- ✅ **自动监听** - 无需手动输入，收到验证码短信后自动转发
- ✅ **应用识别** - 自动识别短信来源应用（如华为、抖音、招商银行等）
- ✅ **完整内容** - 自动获取完整短信内容，解决通知截断问题
- ✅ **剪贴板** - 收到验证码后自动复制到电脑剪贴板
- ✅ **通知提醒** - 电脑桌面弹出通知显示验证码和应用名称
- ✅ **无需短信权限** - 使用通知监听服务，无需申请敏感权限

## 架构

```
手机短信  →  NotificationListener  →  HTTP POST  →  Go Server  →  WebSocket  →  浏览器扩展
（自动监听）                         （局域网）                    （通知 + 剪贴板）
```

## 效果展示

收到短信：
```
【华为】验证码：762679，用于华为账号登录。请勿转发。
【抖音】验证码761224，用于手机验证码登录
【招商银行】验证码123456，用于登录手机银行
```

电脑通知：
```
验证码 · 华为    →  762679
验证码 · 抖音    →  761224
验证码 · 招商银行 →  123456
```

### 手机 App 界面

![Android App](images/Android%20app.png)

### 浏览器扩展配置

![Edge Extension](images/macos%20edge%20extension.png)

### 桌面通知效果

![Edge Notification](images/macos%20edge%20notification.png)

---

## 运行 SOP

### 1. 启动 Mac 服务端

```bash
cd /Users/mingkun/claude_project/sms-sync/server
./sms-sync-server -secret <你的密钥>
```

**参数说明：**
- `-secret`：共享密钥，手机 App 和浏览器扩展需填写相同的值
- `-addr`：监听地址，默认 `:8765`

验证服务正常：
```bash
curl http://localhost:8765/health
# 返回 {"status":"ok"} 即正常
```

**开机自启（可选）：**
```bash
# 查看 Mac 局域网 IP
ipconfig getifaddr en0

# 后台运行
nohup ./sms-sync-server -secret <密钥> > ~/sms-sync.log 2>&1 &
```

---

### 2. 安装浏览器扩展（Edge/Chrome）

1. 打开 `edge://extensions/`
2. 开启右上角**开发人员模式**
3. 点**加载解压缩的扩展** → 选择 `sms-sync/extension/` 目录
4. 点扩展图标，填入：
   - 服务器地址：Mac 的局域网 IP（如 `192.168.3.7`）
   - 端口：`8765`
   - 密钥：与服务端一致
5. 点**保存并连接**，显示"连接成功 ✓"即可

> Mac 系统需开启 Edge 通知权限：**系统设置 → 通知 → Microsoft Edge → 允许通知**

---

### 3. 安装 Android App

#### 编译安装

```bash
cd /Users/mingkun/claude_project/sms-sync/android-app
./gradlew assembleDebug
```

APK 输出位置：`android-app/app/build/outputs/apk/debug/app-debug.apk`

将 APK 安装到手机后，首次打开 App：
1. 填入服务器地址（Mac 局域网 IP）、端口、密钥
2. 点**保存配置**
3. 开启服务开关

#### 权限说明

App 申请的权限及用途：

| 权限 | 用途 |
|------|------|
| `INTERNET` | 向电脑服务端发送验证码 |
| `FOREGROUND_SERVICE` | 保持后台运行 |
| `FOREGROUND_SERVICE_DATA_SYNC` | 数据同步类型前台服务 |
| `POST_NOTIFICATIONS` | 发送推送通知 |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | 请求忽略电池优化 |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | 监听短信通知 |

**注意：** App **不需要**短信权限（READ_SMS、RECEIVE_SMS），使用通知监听服务方案，无需申请敏感权限。

首次使用需要手动授权通知访问权限：
- 设置 → 应用 → SMS Sync → 通知使用权限
- 开启 SMS Sync 的通知访问权限

#### 电池优化

为确保后台稳定运行，建议关闭电池优化：
- 设置 → 应用 → SMS Sync → 电池
- 关闭"优化电池使用"

---

### 4. 鸿蒙app

鸿蒙6.0注重隐私保护，权限管控非常严格，不允许第三方app申请读取短信权限和订阅通知权限。所以没办法本需求功能。

### 5. 日常使用

1. 确保手机和 Mac 连接同一 WiFi
2. Mac 上启动 `sms-sync-server`
3. 浏览器导入`sms-sync`扩展，并配置服务器地址、端口、密钥
4. 手机安装`sms-sync`app，并配置服务器地址、端口、密钥
5. 手机收到验证码短信后，App自动监听并转发
6. Mac 桌面弹出通知，验证码已自动复制到剪贴板，直接粘贴即可

**注意：** 需要保持 App 在后台运行（可锁定后台不被清理）

---

## 技术实现原理

### Android App

#### 核心技术

- **Kotlin** + **Jetpack Compose** - UI 开发
- **NotificationListenerService** - 监听系统通知
- **OkHttp** - HTTP 网络请求

#### 依赖库

| 库 | 版本 | 用途 |
|---|---|---|
| `androidx.core:core-ktx` | 1.12.0 | Kotlin 扩展 |
| `androidx.lifecycle:lifecycle-runtime-ktx` | 2.7.0 | 生命周期管理 |
| `androidx.activity:activity-compose` | 1.8.2 | Compose 集成 |
| `androidx.compose.*` | 2024.01.00 | Compose UI |
| `com.squareup.okhttp3:okhttp` | 4.12.0 | HTTP 客户端 |

#### 实现原理

```
1. NotificationListenerService 注册为系统通知监听器
2. 收到短信通知时，通过 sbn.notification.extras 获取通知内容
3. 使用 VerificationCodeParser 解析验证码和应用名称
   - 验证码提取：搜索"验证码"等关键字后的4-8位数字
   - 应用名提取：匹配【应用名】或[应用名]格式
4. 通过 OkHttp 发送 HTTP POST 到服务端
5. 服务端通过 WebSocket 广播给浏览器扩展
6. 浏览器扩展显示通知并复制验证码到剪贴板
```

### 服务端

- **Go** + **Gorilla WebSocket** - 轻量级 WebSocket 服务

### 浏览器扩展

- **Chrome Extension** - WebSocket 客户端 + 桌面通知

---

## 重新编译服务端

```bash
cd /Users/mingkun/claude_project/sms-sync/server
go build -o sms-sync-server .
```

## 运行测试

```bash
cd /Users/mingkun/claude_project/sms-sync/server
go test ./...
```

## 手动测试推送（curl 模拟手机）

```bash
# 简单推送
curl -X POST http://localhost:8765/push \
  -H "Content-Type: application/json" \
  -d '{"code":"123456","source":"com.android.mms","secret":"<你的密钥>"}'

# 带应用名称推送
curl -X POST http://localhost:8765/push \
  -H "Content-Type: application/json" \
  -d '{"code":"762679","source":"com.android.mms","app":"华为","secret":"<你的密钥>"}'
```
