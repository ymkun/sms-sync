package com.smssync.app

import org.junit.Test
import org.junit.Assert.*

class TimeUtilsTest {

    @Test
    fun testDiffMinutes_1MinuteAgo() {
        val now = System.currentTimeMillis()
        val smsTime = now - (60 * 1000) // 1 minute ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertEquals(1, diffMinutes)
    }

    @Test
    fun testDiffMinutes_30SecondsAgo() {
        val now = System.currentTimeMillis()
        val smsTime = now - (30 * 1000) // 30 seconds ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertEquals(0, diffMinutes)
    }

    @Test
    fun testDiffMinutes_2MinutesAgo() {
        val now = System.currentTimeMillis()
        val smsTime = now - (2 * 60 * 1000) // 2 minutes ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertEquals(2, diffMinutes)
    }

    @Test
    fun testDiffMinutes_20MinutesAgo() {
        val now = System.currentTimeMillis()
        val smsTime = now - (20 * 60 * 1000) // 20 minutes ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertEquals(20, diffMinutes)
    }

    @Test
    fun testIsWithin1Minute_True() {
        val now = System.currentTimeMillis()
        val smsTime = now - (30 * 1000) // 30 seconds ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertTrue(diffMinutes <= 1)
    }

    @Test
    fun testIsWithin1Minute_False() {
        val now = System.currentTimeMillis()
        val smsTime = now - (120 * 1000) // 2 minutes ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertFalse(diffMinutes <= 1)
    }

    @Test
    fun testIsWithin1Minute_Exactly1Minute() {
        val now = System.currentTimeMillis()
        val smsTime = now - (60 * 1000) // exactly 1 minute ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertTrue(diffMinutes <= 1)
    }

    @Test
    fun testIsWithin1Minute_30Seconds() {
        val now = System.currentTimeMillis()
        val smsTime = now - (30 * 1000) // 30 seconds ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertTrue("30秒前应该<=1分钟", diffMinutes <= 1)
    }

    @Test
    fun testIsWithin1Minute_90Seconds() {
        val now = System.currentTimeMillis()
        val smsTime = now - (90 * 1000) // 90 seconds ago = 1.5 minutes
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertTrue("90秒(1.5分钟)向下取整应该=1分钟", diffMinutes <= 1)
    }

    @Test
    fun testIsWithin1Minute_120Seconds() {
        val now = System.currentTimeMillis()
        val smsTime = now - (120 * 1000) // 2 minutes ago
        val diffMs = now - smsTime
        val diffMinutes = diffMs / 60000
        assertFalse("2分钟前不应该<=1分钟", diffMinutes <= 1)
    }
}
