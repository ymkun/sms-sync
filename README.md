# SMS Sync - 局域网验证码同步工具

将手机验证码同步到 Mac/PC，收到验证码后在手机 App 输入发送，电脑自动弹通知并复制到剪贴板。

## 架构

```
鸿蒙手机 App  →  HTTP POST  →  Mac Go 服务  →  WebSocket  →  Edge/Chrome 扩展
（手动输入）                   （局域网）                    （通知 + 剪贴板）
```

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

### 3. 安装鸿蒙 App

用 DevEco Studio 打开 `sms-sync/harmonyos-app-new`，连接手机后点 Run 安装。

首次打开 App：
1. 填入服务器地址（Mac 局域网 IP）、端口、密钥
2. 点**保存配置**

---

### 4. 日常使用

1. 确保手机和 Mac 连接同一 WiFi
2. Mac 上启动 `sms-sync-server`
3. 收到验证码短信后，打开手机 App
4. 输入验证码 → 点**发送到电脑**
5. Mac 桌面弹出通知，验证码已自动复制到剪贴板，直接粘贴即可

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
curl -X POST http://localhost:8765/push \
  -H "Content-Type: application/json" \
  -d '{"code":"123456","source":"招商银行","secret":"<你的密钥>"}'
```
