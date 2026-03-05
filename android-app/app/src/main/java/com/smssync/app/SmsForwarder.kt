package com.smssync.app

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.InetAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

class SmsForwarder(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val prefs = PreferencesManager(context)
    private val debugLog = DebugLogManager(context)
    private val jsonMediaType = "application/json".toMediaType()

    fun sendCode(code: String, source: String, appName: String? = null): Boolean {
        debugLog.addLog("[Forwarder] ========== 开始发送 ==========")
        debugLog.addLog("[Forwarder] 验证码: $code")
        debugLog.addLog("[Forwarder] 来源: $source")
        if (appName != null) {
            debugLog.addLog("[Forwarder] 应用名称: $appName")
        }
        
        if (!prefs.isConfigured()) {
            debugLog.addLog("[Forwarder] 错误: 未配置服务器信息")
            debugLog.addLog("[Forwarder] serverIp=${prefs.serverIp}, secret=${if (prefs.secret.isNotEmpty()) "已设置" else "未设置"}")
            return false
        }

        val fullUrl = prefs.getFullUrl()
        val url = "$fullUrl/push"
        val secret = prefs.secret

        debugLog.addLog("[Forwarder] 完整URL: $url")
        debugLog.addLog("[Forwarder] 服务器IP: ${prefs.serverIp}")
        debugLog.addLog("[Forwarder] 端口: ${prefs.serverPort}")
        debugLog.addLog("[Forwarder] 密钥: ${if (secret.isNotEmpty()) "已设置(${secret.length}字符)" else "未设置"}")
        
        // 测试网络连接
        debugLog.addLog("[Forwarder] --- 网络测试开始 ---")
        testNetworkConnection(prefs.serverIp, prefs.serverPort.toIntOrNull() ?: 8765)
        debugLog.addLog("[Forwarder] --- 网络测试结束 ---")

        val json = buildString {
            append("{\n")
            append("    \"code\": \"$code\",\n")
            append("    \"source\": \"$source\"")
            if (appName != null) {
                append(",\n    \"app\": \"$appName\"")
            }
            append(",\n    \"secret\": \"$secret\"\n")
            append("}")
        }

        debugLog.addLog("[Forwarder] 请求JSON: $json")

        return try {
            debugLog.addLog("[Forwarder] 创建HTTP请求...")
            val requestBody = json.toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .header("Content-Type", "application/json")
                .build()

            debugLog.addLog("[Forwarder] 发送HTTP请求...")
            val startTime = System.currentTimeMillis()
            
            client.newCall(request).execute().use { response ->
                val elapsed = System.currentTimeMillis() - startTime
                debugLog.addLog("[Forwarder] 响应时间: ${elapsed}ms")
                debugLog.addLog("[Forwarder] 响应码: ${response.code}")
                debugLog.addLog("[Forwarder] 响应消息: ${response.message}")
                debugLog.addLog("[Forwarder] 协议: ${response.protocol}")
                
                val responseBody = response.body?.string() ?: ""
                if (responseBody.isNotEmpty()) {
                    debugLog.addLog("[Forwarder] 响应内容: $responseBody")
                }

                val success = response.isSuccessful
                if (success) {
                    debugLog.addLog("[Forwarder] ========== 发送成功! ==========")
                } else {
                    debugLog.addLog("[Forwarder] ========== 发送失败 ==========")
                    debugLog.addLog("[Forwarder] 失败原因: HTTP ${response.code} ${response.message}")
                }
                success
            }
        } catch (e: java.net.ConnectException) {
            debugLog.addLog("[Forwarder] ========== 连接失败 ==========")
            debugLog.addLog("[Forwarder] 异常类型: ConnectException")
            debugLog.addLog("[Forwarder] 错误信息: ${e.message}")
            debugLog.addLog("[Forwarder] 原因: 无法连接到服务器 ${prefs.serverIp}:${prefs.serverPort}")
            debugLog.addLog("[Forwarder] 可能原因:")
            debugLog.addLog("[Forwarder]   1. 服务器未启动")
            debugLog.addLog("[Forwarder]   2. IP地址或端口错误")
            debugLog.addLog("[Forwarder]   3. 防火墙阻止连接")
            debugLog.addLog("[Forwarder]   4. 手机和电脑不在同一WiFi")
            false
        } catch (e: java.net.SocketTimeoutException) {
            debugLog.addLog("[Forwarder] ========== 连接超时 ==========")
            debugLog.addLog("[Forwarder] 异常类型: SocketTimeoutException")
            debugLog.addLog("[Forwarder] 错误信息: ${e.message}")
            debugLog.addLog("[Forwarder] 原因: 连接服务器超时")
            false
        } catch (e: java.net.UnknownHostException) {
            debugLog.addLog("[Forwarder] ========== DNS解析失败 ==========")
            debugLog.addLog("[Forwarder] 异常类型: UnknownHostException")
            debugLog.addLog("[Forwarder] 错误信息: ${e.message}")
            debugLog.addLog("[Forwarder] 原因: 无法解析主机名 ${prefs.serverIp}")
            false
        } catch (e: javax.net.ssl.SSLHandshakeException) {
            debugLog.addLog("[Forwarder] ========== SSL错误 ==========")
            debugLog.addLog("[Forwarder] 异常类型: SSLHandshakeException")
            debugLog.addLog("[Forwarder] 错误信息: ${e.message}")
            debugLog.addLog("[Forwarder] 原因: SSL握手失败")
            false
        } catch (e: Exception) {
            debugLog.addLog("[Forwarder] ========== 未知错误 ==========")
            debugLog.addLog("[Forwarder] 异常类型: ${e.javaClass.simpleName}")
            debugLog.addLog("[Forwarder] 错误信息: ${e.message}")
            e.printStackTrace()
            false
        }
    }

    private fun testNetworkConnection(host: String, port: Int) {
        // 测试1: DNS解析
        try {
            val address = InetAddress.getByName(host)
            debugLog.addLog("[Forwarder] DNS解析: $host -> ${address.hostAddress}")
        } catch (e: Exception) {
            debugLog.addLog("[Forwarder] DNS解析失败: ${e.message}")
            return
        }

        // 测试2: Ping测试
        try {
            val address = InetAddress.getByName(host)
            val reachable = address.isReachable(5000)
            debugLog.addLog("[Forwarder] Ping测试: ${if (reachable) "成功" else "失败"}")
        } catch (e: Exception) {
            debugLog.addLog("[Forwarder] Ping测试失败: ${e.message}")
        }

        // 测试3: TCP端口连接
        try {
            val socket = Socket()
            socket.connect(java.net.InetSocketAddress(host, port), 5000)
            debugLog.addLog("[Forwarder] TCP端口 $port: 开放")
            socket.close()
        } catch (e: Exception) {
            debugLog.addLog("[Forwarder] TCP端口 $port: 关闭或无法访问")
            debugLog.addLog("[Forwarder] 端口测试错误: ${e.message}")
        }
    }
}
