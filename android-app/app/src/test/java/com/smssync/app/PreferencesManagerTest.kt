package com.smssync.app

import android.content.Context
import android.content.SharedPreferences
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import org.mockito.Mockito.*

class PreferencesManagerTest {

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
        `when`(mockEditor.putString(anyString(), any())).thenReturn(mockEditor)
        `when`(mockEditor.putBoolean(anyString(), anyBoolean())).thenReturn(mockEditor)
        `when`(mockEditor.remove(anyString())).thenReturn(mockEditor)
        doNothing().`when`(mockEditor).apply()
    }

    // ========== Server IP 测试 ==========
    
    @Test
    fun testGetServerIp_default() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("")
        val prefs = PreferencesManager(mockContext)
        assertEquals("", prefs.serverIp)
    }

    @Test
    fun testSetServerIp() {
        val prefs = PreferencesManager(mockContext)
        prefs.serverIp = "192.168.1.100"
        verify(mockEditor).putString("server_ip", "192.168.1.100")
    }

    @Test
    fun testGetServerIp_saved() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("192.168.1.100")
        val prefs = PreferencesManager(mockContext)
        assertEquals("192.168.1.100", prefs.serverIp)
    }

    // ========== Server Port 测试 ==========
    
    @Test
    fun testGetServerPort_default() {
        `when`(mockSharedPreferences.getString("server_port", "8765")).thenReturn("8765")
        val prefs = PreferencesManager(mockContext)
        assertEquals("8765", prefs.serverPort)
    }

    @Test
    fun testSetServerPort() {
        val prefs = PreferencesManager(mockContext)
        prefs.serverPort = "9000"
        verify(mockEditor).putString("server_port", "9000")
    }

    // ========== Secret 测试 ==========
    
    @Test
    fun testGetSecret_default() {
        `when`(mockSharedPreferences.getString("secret", "")).thenReturn("")
        val prefs = PreferencesManager(mockContext)
        assertEquals("", prefs.secret)
    }

    @Test
    fun testSetSecret() {
        val prefs = PreferencesManager(mockContext)
        prefs.secret = "mysecret"
        verify(mockEditor).putString("secret", "mysecret")
    }

    // ========== Service Enabled 测试 ==========
    
    @Test
    fun testGetServiceEnabled_default() {
        `when`(mockSharedPreferences.getBoolean("service_enabled", false)).thenReturn(false)
        val prefs = PreferencesManager(mockContext)
        assertFalse(prefs.isServiceEnabled)
    }

    @Test
    fun testSetServiceEnabled() {
        val prefs = PreferencesManager(mockContext)
        prefs.isServiceEnabled = true
        verify(mockEditor).putBoolean("service_enabled", true)
    }

    // ========== isConfigured 测试 ==========
    
    @Test
    fun testIsConfigured_true() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("192.168.1.100")
        `when`(mockSharedPreferences.getString("secret", "")).thenReturn("mysecret")
        val prefs = PreferencesManager(mockContext)
        assertTrue(prefs.isConfigured())
    }

    @Test
    fun testIsConfigured_false_noIp() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("")
        `when`(mockSharedPreferences.getString("secret", "")).thenReturn("mysecret")
        val prefs = PreferencesManager(mockContext)
        assertFalse(prefs.isConfigured())
    }

    @Test
    fun testIsConfigured_false_noSecret() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("192.168.1.100")
        `when`(mockSharedPreferences.getString("secret", "")).thenReturn("")
        val prefs = PreferencesManager(mockContext)
        assertFalse(prefs.isConfigured())
    }

    @Test
    fun testIsConfigured_false_bothEmpty() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("")
        `when`(mockSharedPreferences.getString("secret", "")).thenReturn("")
        val prefs = PreferencesManager(mockContext)
        assertFalse(prefs.isConfigured())
    }

    // ========== getFullUrl 测试 ==========
    
    @Test
    fun testGetFullUrl_default() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("192.168.1.100")
        `when`(mockSharedPreferences.getString("server_port", "8765")).thenReturn("8765")
        val prefs = PreferencesManager(mockContext)
        assertEquals("http://192.168.1.100:8765", prefs.getFullUrl())
    }

    @Test
    fun testGetFullUrl_customPort() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("192.168.1.100")
        `when`(mockSharedPreferences.getString("server_port", "8765")).thenReturn("9000")
        val prefs = PreferencesManager(mockContext)
        assertEquals("http://192.168.1.100:9000", prefs.getFullUrl())
    }

    @Test
    fun testGetFullUrl_differentIp() {
        `when`(mockSharedPreferences.getString("server_ip", "")).thenReturn("10.0.0.1")
        `when`(mockSharedPreferences.getString("server_port", "8765")).thenReturn("8080")
        val prefs = PreferencesManager(mockContext)
        assertEquals("http://10.0.0.1:8080", prefs.getFullUrl())
    }
}
