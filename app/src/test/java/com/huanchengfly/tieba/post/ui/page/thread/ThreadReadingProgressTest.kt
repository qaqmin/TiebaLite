package com.huanchengfly.tieba.post.ui.page.thread

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadReadingProgressTest {
    @Test
    fun `upsert ignores floors below threshold, deduplicates by threadId, and enforces LRU cap`() {
        val ignored = ThreadReadingProgressStore.upsert(
            emptyList(),
            ReadingProgress(threadId = 100L, floor = 2, postId = 10L, updatedAt = 1L),
        )
        assertTrue(ignored.isEmpty())

        val r1 = ReadingProgress(101L, 5, 1001L, 100L)
        val r2 = ReadingProgress(102L, 12, 1002L, 200L)
        val r3 = ReadingProgress(103L, 20, 1003L, 300L)
        var list = ThreadReadingProgressStore.upsert(emptyList(), r1, maxEntries = 2)
        list = ThreadReadingProgressStore.upsert(list, r2, maxEntries = 2)
        list = ThreadReadingProgressStore.upsert(list, r3, maxEntries = 2)
        assertEquals(listOf(103L, 102L), list.map { it.threadId })

        val r2Updated = ReadingProgress(102L, 35, 1099L, 400L)
        list = ThreadReadingProgressStore.upsert(list, r2Updated, maxEntries = 2)
        assertEquals(listOf(102L, 103L), list.map { it.threadId })
        assertEquals(35, list.first().floor)
    }
}
