package com.smssync.app

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mockito.*

class SmsLogManagerTest {

    private lateinit var mockContext: Context
    private lateinit var mockSharedPreferences: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor

    @Before
    fun setup() {
        mockContext = mock(Context::class.java)
        mockSharedPreferences = mock(SharedPreferences::class.java)
        mockEditor = mock(SharedPreferences.Editor::class.java)

        `when`(mockContext.getSharedPreferences(anyString(), anyInt()))
            .thenReturn(mockSharedPreferences)
        `when`(mockSharedPreferences.edit()).thenReturn(mockEditor)
        `when`(mockEditor.putString(anyString(), anyString())).thenReturn(mockEditor)
        `when`(mockEditor.remove(anyString())).thenReturn(mockEditor)
        doNothing().`when`(mockEditor).apply()
        `when`(mockSharedPreferences.getString(anyString(), anyString())).thenReturn("")
    }

    // ========== addSmsLog 测试 ==========
    
    @Test
    fun testAddSmsLog_withCode() {
        val logManager = SmsLogManager(mockContext)
        logManager.addSmsLog("1065500", "验证码123456", true, "123456")
        verify(mockEditor).putString(eq("sms_logs"), anyString())
    }

    @Test
    fun testAddSmsLog_withoutCode() {
        val logManager = SmsLogManager(mockContext)
        logManager.addSmsLog("1065500", "您的快递已送达", false, null)
        verify(mockEditor).putString(eq("sms_logs"), anyString())
    }

    @Test
    fun testAddSmsLog_emptyContent() {
        val logManager = SmsLogManager(mockContext)
        logManager.addSmsLog("1065500", "", false, null)
        verify(mockEditor).putString(eq("sms_logs"), anyString())
    }

    @Test
    fun testAddSmsLog_multiple() {
        val logManager = SmsLogManager(mockContext)
        logManager.addSmsLog("1065500", "验证码123456", true, "123456")
        logManager.addSmsLog("95555", "验证码654321", true, "654321")
        verify(mockEditor, times(2)).putString(eq("sms_logs"), anyString())
    }

    // ========== getSmsLogs 测试 ==========
    
    @Test
    fun testGetSmsLogs_empty() {
        `when`(mockSharedPreferences.getString("sms_logs", "")).thenReturn("")
        val logManager = SmsLogManager(mockContext)
        assertTrue(logManager.getSmsLogs().isEmpty())
    }

    @Test
    fun testGetSmsLogs_withData() {
        val existingLogs = "10:00:00 | 1065500 | ✅ 123456\n10:01:00 | 95555 | 无验证码"
        `when`(mockSharedPreferences.getString("sms_logs", "")).thenReturn(existingLogs)
        val logManager = SmsLogManager(mockContext)
        val logs = logManager.getSmsLogs()
        assertEquals(2, logs.size)
    }

    @Test
    fun testGetSmsLogs_singleLine() {
        `when`(mockSharedPreferences.getString("sms_logs", "")).thenReturn("10:00:00 | 1065500 | ✅ 123456")
        val logManager = SmsLogManager(mockContext)
        val logs = logManager.getSmsLogs()
        assertEquals(1, logs.size)
    }

    // ========== clearSmsLogs 测试 ==========
    
    @Test
    fun testClearSmsLogs() {
        val logManager = SmsLogManager(mockContext)
        logManager.clearSmsLogs()
        verify(mockEditor).remove("sms_logs")
        verify(mockEditor).apply()
    }
}
