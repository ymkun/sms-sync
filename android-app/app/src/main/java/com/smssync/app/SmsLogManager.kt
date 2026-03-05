package com.smssync.app

import android.content.Context
import android.content.SharedPreferences

class SmsLogManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun addSmsLog(sender: String, content: String, hasCode: Boolean, code: String?) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        
        val logLine = "$timestamp | $sender | ${if (hasCode && code != null) "✅ $code" else "无验证码"}"
        
        val currentLogs = getSmsLogs()
        val allLogs = (listOf(logLine) + currentLogs).take(50)
        prefs.edit().putString(KEY_SMS_LOGS, allLogs.joinToString("\n")).apply()
    }

    fun getSmsLogs(): List<String> {
        val logs = prefs.getString(KEY_SMS_LOGS, "") ?: ""
        return if (logs.isEmpty()) emptyList() else logs.split("\n")
    }

    fun clearSmsLogs() {
        prefs.edit().remove(KEY_SMS_LOGS).apply()
    }

    companion object {
        private const val PREFS_NAME = "sms_logs"
        private const val KEY_SMS_LOGS = "sms_logs"
    }
}
