# Tasks - Android 短信验证码转发应用

## 开发任务列表

- [x] Task 1: 创建 Android 项目结构和基础配置
  - [x] 创建 Android 项目（使用 Kotlin + Jetpack Compose）
  - [x] 配置 build.gradle 依赖
  - [x] 配置 AndroidManifest.xml 权限

- [x] Task 2: 实现短信监听服务
  - [x] 创建 SmsReceiver (BroadcastReceiver)
  - [x] 实现 onReceive 方法监听短信
  - [x] 注册 BroadcastReceiver

- [x] Task 3: 实现验证码识别算法
  - [x] 创建 VerificationCodeParser 类
  - [x] 实现正则表达式匹配验证码
  - [x] 测试多种验证码格式

- [x] Task 4: 实现网络发送功能
  - [x] 创建 SmsForwarder 网络发送类
  - [x] 实现 HTTP POST 发送到电脑服务端
  - [x] 处理网络请求响应

- [x] Task 5: 实现配置管理
  - [x] 创建 PreferencesManager 配置管理类
  - [x] 实现 SharedPreferences 存储
  - [x] 保存/读取服务器IP、端口、密钥

- [x] Task 6: 实现 UI 界面
  - [x] 创建主界面（Compose UI）
  - [x] 显示服务状态
  - [x] 添加配置输入框（IP、端口、密钥）
  - [x] 添加服务开关按钮

- [x] Task 7: 实现权限请求
  - [x] 请求短信 READ_SMS 权限
  - [x] 处理权限拒绝情况

- [ ] Task 8: 测试和验证
  - [ ] 单元测试验证码识别
  - [ ] 模拟测试 HTTP 发送
  - [ ] 集成测试完整流程
