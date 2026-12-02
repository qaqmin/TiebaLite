package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OKSignerPolicyTest {

    @Test
    fun `computeDelayMs returns default 2000ms when slowMode is disabled`() {
        assertEquals(2000L, OKSignerPolicy.computeDelayMs(slowMode = false))
    }

    @Test
    fun `computeDelayMs respects slowMode bounds`() {
        val deterministic = OKSignerPolicy.computeDelayMs(slowMode = true) { min, max ->
            assertEquals(3500, min)
            assertEquals(8000, max)
            5123
        }
        assertEquals(5123L, deterministic)
    }

    @Test
    fun `deduplicateForums removes blanks, duplicates, and enforces cap`() {
        val input = listOf(
            "101" to "android",
            "101" to "android_dup",
            "" to "empty_id",
            null to "null_id",
            "102" to "   ",
            "103" to "kotlin",
            "104" to "compose",
        )
        val deduped = OKSignerPolicy.deduplicateForums(input, maxLimit = 2)
        assertEquals(listOf("101" to "android", "103" to "kotlin"), deduped)
    }

    @Test
    fun `already signed and retryable error classification works accurately`() {
        assertTrue(OKSignerPolicy.isAlreadySignedError(160002, ""))
        assertTrue(OKSignerPolicy.isAlreadySignedError(0, "亲，你之前已经签过了"))
        assertFalse(OKSignerPolicy.isRetryableError(160002, "已经签过了"))
        assertFalse(OKSignerPolicy.isRetryableError(1, "请先登录"))
        assertTrue(OKSignerPolicy.isRetryableError(-1, "timeout"))
        assertTrue(OKSignerPolicy.isRetryableError(500, "server busy"))
    }

    @Test
    fun `summary formatBrief includes retry note and failed forums`() {
        val summary = OKSignSummary(
            total = 10,
            newlySigned = 7,
            alreadySigned = 2,
            retriedSuccess = 1,
            failedForums = listOf("测试吧"),
            finishedAt = 123456L,
        )
        val text = summary.formatBrief()
        assertTrue(text.contains("新签 7 · 已签 2 · 失败 1"))
        assertTrue(text.contains("重试挽回 1 个"))
        assertTrue(text.contains("测试吧"))
    }

    @Test
    fun `computeNextAutoSignTimeMillis rolls past time to next day and handles invalid input`() {
        val baseCal = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.DECEMBER, 2, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val now = baseCal.timeInMillis

        // 15:30 is later today
        val laterToday = TiebaUtil.computeNextAutoSignTimeMillis("15:30", now)
        val c1 = java.util.Calendar.getInstance().apply { timeInMillis = laterToday }
        org.junit.Assert.assertEquals(2, c1.get(java.util.Calendar.DAY_OF_MONTH))
        org.junit.Assert.assertEquals(15, c1.get(java.util.Calendar.HOUR_OF_DAY))
        org.junit.Assert.assertEquals(30, c1.get(java.util.Calendar.MINUTE))

        // 09:00 already passed -> rolls to Dec 3 09:00
        val tomorrow = TiebaUtil.computeNextAutoSignTimeMillis("09:00", now)
        val c2 = java.util.Calendar.getInstance().apply { timeInMillis = tomorrow }
        org.junit.Assert.assertEquals(3, c2.get(java.util.Calendar.DAY_OF_MONTH))
        org.junit.Assert.assertEquals(9, c2.get(java.util.Calendar.HOUR_OF_DAY))
        org.junit.Assert.assertEquals(0, c2.get(java.util.Calendar.MINUTE))

        // Malformed input falls back to 09:00 next day
        val fallback = TiebaUtil.computeNextAutoSignTimeMillis("invalid", now)
        org.junit.Assert.assertEquals(tomorrow, fallback)
    }
}
