package com.smssync.app

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mockito.*

class DebugLogManagerTest {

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

    // ========== addLog 测试 ==========
    
    @Test
    fun testAddLog() {
        val logManager = DebugLogManager(mockContext)
        logManager.addLog("[TAG] Test message")
        verify(mockEditor).putString(eq("logs"), anyString())
    }

    @Test
    fun testAddLog_multiple() {
        val logManager = DebugLogManager(mockContext)
        logManager.addLog("[TAG1] Message 1")
        logManager.addLog("[TAG2] Message 2")
        verify(mockEditor, times(2)).putString(eq("logs"), anyString())
    }

    // ========== getLogs 测试 ==========
    
    @Test
    fun testGetLogs_empty() {
        `when`(mockSharedPreferences.getString("logs", "")).thenReturn("")
        val logManager = DebugLogManager(mockContext)
        assertTrue(logManager.getLogs().isEmpty())
    }

    @Test
    fun testGetLogs_withData() {
        val existingLogs = "10:00:00 [TAG] Message 1\n10:01:00 [TAG] Message 2"
        `when`(mockSharedPreferences.getString("logs", "")).thenReturn(existingLogs)
        val logManager = DebugLogManager(mockContext)
        val logs = logManager.getLogs()
        assertEquals(2, logs.size)
    }

    @Test
    fun testGetLogs_singleLine() {
        `when`(mockSharedPreferences.getString("logs", "")).thenReturn("10:00:00 [TAG] Single log")
        val logManager = DebugLogManager(mockContext)
        val logs = logManager.getLogs()
        assertEquals(1, logs.size)
    }

    // ========== getAllLogsText 测试 ==========
    
    @Test
    fun testGetAllLogsText_empty() {
        `when`(mockSharedPreferences.getString("logs", "")).thenReturn("")
        val logManager = DebugLogManager(mockContext)
        assertEquals("", logManager.getAllLogsText())
    }

    @Test
    fun testGetAllLogsText_withData() {
        val existingLogs = "10:00:00 [TAG] Message 1\n10:01:00 [TAG] Message 2"
        `when`(mockSharedPreferences.getString("logs", "")).thenReturn(existingLogs)
        val logManager = DebugLogManager(mockContext)
        assertEquals(existingLogs, logManager.getAllLogsText())
    }

    // ========== clearLogs 测试 ==========
    
    @Test
    fun testClearLogs() {
        val logManager = DebugLogManager(mockContext)
        logManager.clearLogs()
        verify(mockEditor).remove("logs")
        verify(mockEditor).apply()
    }
}
