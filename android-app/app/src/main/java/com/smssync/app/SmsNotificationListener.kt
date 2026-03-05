package com.smssync.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import java.util.concurrent.Executors

class SmsNotificationListener : NotificationListenerService() {

    private lateinit var prefs: PreferencesManager
    private lateinit var debugLog: DebugLogManager
    private lateinit var smsLog: SmsLogManager
    private val executor = Executors.newSingleThreadExecutor()

    companion object {
        private const val SMS_PACKAGE = "com.android.mms"
    }

    override fun onCreate() {
        super.onCreate()
        prefs = PreferencesManager(applicationContext)
        debugLog = DebugLogManager(applicationContext)
        smsLog = SmsLogManager(applicationContext)
        debugLog.addLog("[NotificationListener] 服务已创建")
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (sbn.packageName != SMS_PACKAGE) {
            return
        }
        
        debugLog.addLog("[NotificationListener] 收到短信通知: ${sbn.packageName}")
        
        if (!prefs.isServiceEnabled) {
            debugLog.addLog("[NotificationListener] 服务未开启，跳过")
            return
        }

        if (!prefs.isConfigured()) {
            debugLog.addLog("[NotificationListener] 未配置服务器，跳过")
            return
        }

        val extras = sbn.notification.extras
        if (extras != null) {
            var content = extras.getCharSequence("android.text")?.toString() ?: ""
            
            val bigText = extras.getCharSequence("android.bigText")?.toString()
            if (!bigText.isNullOrEmpty()) {
                content = bigText
            }
            
            debugLog.addLog("[NotificationListener] 内容长度: ${content.length}, 内容: ${content.take(100)}")
            
            val result = VerificationCodeParser.parseWithApp(content)
            
            if (result != null) {
                debugLog.addLog("[NotificationListener] >>> 识别到验证码: ${result.code} <<<")
                if (result.appName != null) {
                    debugLog.addLog("[NotificationListener] >>> 应用名称: ${result.appName} <<<")
                }
                
                val sender = sbn.packageName ?: "未知"
                smsLog.addSmsLog(sender, content.take(50), true, result.code)
                
                // 在后台线程执行网络请求
                executor.execute {
                    val forwarder = SmsForwarder(applicationContext)
                    val success = forwarder.sendCode(result.code, sender, result.appName)
                    
                    if (success) {
                        debugLog.addLog("[NotificationListener] >>> 发送成功! <<<")
                    } else {
                        debugLog.addLog("[NotificationListener] >>> 发送失败! <<<")
                    }
                }
            }
        }
    }

    override fun onListenerConnected() {
        debugLog.addLog("[NotificationListener] 通知监听服务已连接")
    }

    override fun onListenerDisconnected() {
        debugLog.addLog("[NotificationListener] 通知监听服务已断开")
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
        debugLog.addLog("[NotificationListener] 通知监听服务已销毁")
    }
}
