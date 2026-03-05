package com.smssync.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SMSSyncApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SMSSyncApp() {
    val context = LocalContext.current
    val prefs = remember { PreferencesManager(context) }
    val debugLog = remember { DebugLogManager(context) }
    val smsLog = remember { SmsLogManager(context) }

    var serverIp by remember { mutableStateOf(prefs.serverIp) }
    var serverPort by remember { mutableStateOf(prefs.serverPort) }
    var secret by remember { mutableStateOf(prefs.secret) }
    var isServiceEnabled by remember { mutableStateOf(prefs.isServiceEnabled) }
    var hasNotificationPermission by remember { mutableStateOf(checkNotificationPermission(context)) }
    var debugLogs by remember { mutableStateOf(debugLog.getLogs()) }
    var smsLogs by remember { mutableStateOf(smsLog.getSmsLogs()) }

    var ipError by remember { mutableStateOf(false) }
    var portError by remember { mutableStateOf(false) }
    var secretError by remember { mutableStateOf(false) }

    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("SMS Sync") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 权限状态
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasNotificationPermission) 
                            MaterialTheme.colorScheme.primaryContainer 
                            else MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "权限状态",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (hasNotificationPermission) 
                                MaterialTheme.colorScheme.onPrimaryContainer 
                                else MaterialTheme.colorScheme.onErrorContainer
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "通知访问权限: ${if (hasNotificationPermission) "已授权" else "未授权"}",
                                color = if (hasNotificationPermission) MaterialTheme.colorScheme.onPrimaryContainer 
                                    else MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (!hasNotificationPermission) {
                                Button(onClick = { 
                                    hasNotificationPermission = requestNotificationPermission(context) 
                                }) {
                                    Text("授权")
                                }
                            }
                        }
                    }
                }

                // 服务器配置
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "服务器配置",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = serverIp,
                            onValueChange = {
                                serverIp = it
                                ipError = false
                            },
                            label = { Text("服务器 IP 地址") },
                            placeholder = { Text("例如: 192.168.1.100") },
                            isError = ipError,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = serverPort,
                            onValueChange = {
                                serverPort = it
                                portError = false
                            },
                            label = { Text("端口") },
                            placeholder = { Text("默认: 8765") },
                            isError = portError,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )

                        OutlinedTextField(
                            value = secret,
                            onValueChange = {
                                secret = it
                                secretError = false
                            },
                            label = { Text("密钥") },
                            placeholder = { Text("与电脑服务端一致") },
                            isError = secretError,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation()
                        )

                        Button(
                            onClick = {
                                var hasError = false
                                if (serverIp.isBlank()) { ipError = true; hasError = true }
                                if (serverPort.isBlank() || serverPort.toIntOrNull() == null) { portError = true; hasError = true }
                                if (secret.isBlank()) { secretError = true; hasError = true }

                                if (!hasError) {
                                    prefs.serverIp = serverIp
                                    prefs.serverPort = serverPort
                                    prefs.secret = secret
                                    prefs.isServiceEnabled = false
                                    isServiceEnabled = false
                                    Toast.makeText(context, "配置已保存", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("保存配置")
                        }
                    }
                }

                // 服务状态
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "服务状态",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isServiceEnabled) "服务运行中" else "服务已停止",
                                color = if (isServiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Switch(
                                checked = isServiceEnabled,
                                onCheckedChange = { enabled ->
                                    if (!hasNotificationPermission) {
                                        hasNotificationPermission = checkNotificationPermission(context)
                                        if (!hasNotificationPermission) {
                                            hasNotificationPermission = requestNotificationPermission(context)
                                            return@Switch
                                        }
                                    }

                                    if (enabled && !prefs.isConfigured()) {
                                        Toast.makeText(context, "请先配置服务器信息", Toast.LENGTH_SHORT).show()
                                        return@Switch
                                    }

                                    isServiceEnabled = enabled
                                    prefs.isServiceEnabled = enabled

                                    if (enabled) {
                                        val serviceIntent = Intent(context, SmsForegroundService::class.java)
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            context.startForegroundService(serviceIntent)
                                        } else {
                                            context.startService(serviceIntent)
                                        }
                                        Toast.makeText(context, "✅ 服务已开启", Toast.LENGTH_SHORT).show()
                                    } else {
                                        val serviceIntent = Intent(context, SmsForegroundService::class.java)
                                        context.stopService(serviceIntent)
                                        Toast.makeText(context, "服务已停止", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }
                }

                // 调试日志
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "调试日志",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { debugLogs = debugLog.getLogs() }) {
                                    Text("刷新")
                                }
                                Button(onClick = {
                                    val clipboard = context.getSystemService(android.content.ClipboardManager::class.java)
                                    val clip = android.content.ClipData.newPlainText("Logs", debugLog.getAllLogsText())
                                    clipboard?.setPrimaryClip(clip)
                                    Toast.makeText(context, "日志已复制", Toast.LENGTH_SHORT).show()
                                }) {
                                    Text("复制")
                                }
                                Button(onClick = {
                                    debugLog.clearLogs()
                                    debugLogs = emptyList()
                                }) {
                                    Text("清空")
                                }
                            }
                        }

                        OutlinedTextField(
                            value = debugLogs.joinToString("\n"),
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 150.dp),
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }

                // 收到的短信
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "最近收到的短信",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Button(onClick = { smsLogs = smsLog.getSmsLogs() }) {
                                Text("刷新")
                            }
                        }

                        OutlinedTextField(
                            value = smsLogs.joinToString("\n"),
                            onValueChange = {},
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 150.dp),
                            readOnly = true,
                            textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun checkNotificationPermission(context: Context): Boolean {
    val packageName = context.packageName
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return flat?.contains(packageName) == true
}

private fun requestNotificationPermission(context: Context): Boolean {
    return try {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        false
    }
}
