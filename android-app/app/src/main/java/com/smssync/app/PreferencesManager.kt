package com.smssync.app

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var serverIp: String
        get() = prefs.getString(KEY_SERVER_IP, "") ?: ""
        set(value) { prefs.edit().putString(KEY_SERVER_IP, value).apply() }

    var serverPort: String
        get() = prefs.getString(KEY_SERVER_PORT, "8765") ?: "8765"
        set(value) { prefs.edit().putString(KEY_SERVER_PORT, value).apply() }

    var secret: String
        get() = prefs.getString(KEY_SECRET, "") ?: ""
        set(value) { prefs.edit().putString(KEY_SECRET, value).apply() }

    var isServiceEnabled: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ENABLED, false)
        set(value) { prefs.edit().putBoolean(KEY_SERVICE_ENABLED, value).apply() }

    fun isConfigured(): Boolean {
        return serverIp.isNotBlank() && secret.isNotBlank()
    }

    fun getFullUrl(): String {
        return "http://$serverIp:$serverPort"
    }

    companion object {
        private const val PREFS_NAME = "sms_sync_prefs"
        private const val KEY_SERVER_IP = "server_ip"
        private const val KEY_SERVER_PORT = "server_port"
        private const val KEY_SECRET = "secret"
        private const val KEY_SERVICE_ENABLED = "service_enabled"
    }
}
