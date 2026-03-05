# 华为手机短信获取方案计划

## 问题分析

华为手机对短信读取有以下限制：

1. **权限问题**：华为手机对短信权限有严格限制，需要用户手动授予"读取短信"权限（而不是默认授予。

2. **后台限制**，华为 EMUI 可会杀掉后台应用，华为手机会限制后台服务运行，导致 ContentObserver 无法正常工作。

3. **短信应用冲突**
如果用户安装了第三方短信应用（如腾讯短信、华为短信），小米短信），这些应用可能会拦截短信广播或导致 BroadcastReceiver 收不到广播。

4. **电池优化**
华为手机有激进的电池优化策略，会杀死后台服务

5. **通知权限**
华为手机需要"通知权限"才能显示 Toast

## 推荐实施计划

### 歽骤

1. 创建通知监听服务
2. 请求通知权限
3. 添加"通知使用权限
4. 在 App 中请求忽略电池优化
5. 添加"前台服务"保持应用运行
6. 测试验证
7. 编写单元测试验证新功能

8. 更新文档说明

### 文件修改清单

1. `AndroidManifest.xml` - 添加权限、服务声明
2. `SmsNotificationListener.kt` - 新建通知监听服务
3. `MainActivity.kt` - 请求通知权限
4. `SmsForegroundService.kt` - 緻加前台服务逻辑
5. `SmsObserver.kt` - 緻加注释和简化逻辑
6. `SmsReceiver.kt` - 添加注释和简化逻辑
7. `SmsForwardService.kt` - 緻加前台服务类型
8. `SmsLogManager.kt` - 添加单元测试
9. `SmsForwarder.kt` - 添加单元测试
10. `VerificationCodeParser.kt` - 添加单元测试
11. `PreferencesManager.kt` - 添加单元测试
12. `DebugLogManager.kt` - 添加单元测试
13. `TimeUtilsTest.kt` - 添加单元测试
