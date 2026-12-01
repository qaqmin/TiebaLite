package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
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

        repeat(20) {
            val actual = OKSignerPolicy.computeDelayMs(slowMode = true)
            assertTrue("Expected delay in [3500, 8000), got $actual", actual in 3500L until 8000L)
        }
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
}
