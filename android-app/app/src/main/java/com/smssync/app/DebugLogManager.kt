package com.smssync.app

import android.content.Context
import android.content.SharedPreferences

class DebugLogManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun addLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val logLine = "$timestamp $message"
        
        val currentLogs = getLogs()
        val allLogs = (listOf(logLine) + currentLogs).take(100)
        prefs.edit().putString(KEY_LOGS, allLogs.joinToString("\n")).apply()
    }

    fun getLogs(): List<String> {
        val logs = prefs.getString(KEY_LOGS, "") ?: ""
        return if (logs.isEmpty()) emptyList() else logs.split("\n")
    }

    fun getAllLogsText(): String {
        return getLogs().joinToString("\n")
    }

    fun clearLogs() {
        prefs.edit().remove(KEY_LOGS).apply()
    }

    companion object {
        private const val PREFS_NAME = "debug_logs"
        private const val KEY_LOGS = "logs"
    }
}
