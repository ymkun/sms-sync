# 移除短信权限计划

## 分析

### 当前使用的方案
- **NotificationListenerService** - 监听通知栏短信通知
- 只需要通知访问权限，不需要短信权限

### 不再需要的组件
1. **短信权限**：`RECEIVE_SMS`、`READ_SMS`
2. **SmsReceiver**：BroadcastReceiver 方案（已弃用）
3. **SmsObserver**：ContentObserver 方案（已弃用）

### 需要保留的权限
- `INTERNET` - 网络请求
- `FOREGROUND_SERVICE` - 前台服务
- `FOREGROUND_SERVICE_DATA_SYNC` - 前台服务类型
- `POST_NOTIFICATIONS` - 发送通知
- `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` - 电池优化豁免
- `BIND_NOTIFICATION_LISTENER_SERVICE` - 通知监听

## 实施步骤

### 1. 更新 AndroidManifest.xml
- 移除 `RECEIVE_SMS` 权限
- 移除 `READ_SMS` 权限
- 移除 `SmsReceiver` 组件声明

### 2. 更新 MainActivity.kt
- 移除 `hasSmsPermission` 状态变量
- 移除 `checkSmsPermission()` 函数
- 移除 `requestSmsPermission()` 函数
- 移除短信权限检查和请求的 UI 代码
- 简化权限状态卡片，只显示通知权限

### 3. 删除不再需要的文件
- 删除 `SmsReceiver.kt`
- 删除 `SmsObserver.kt`

### 4. 更新 README.md
- 更新权限说明
- 移除短信权限相关描述

## 文件修改清单

| 文件 | 操作 |
|------|------|
| `AndroidManifest.xml` | 移除短信权限和 SmsReceiver 声明 |
| `MainActivity.kt` | 移除短信权限检查逻辑 |
| `SmsReceiver.kt` | 删除 |
| `SmsObserver.kt` | 删除 |
| `README.md` | 更新权限说明 |
