package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import com.huanchengfly.tieba.post.api.models.protos.AlaLiveInfo
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.repository.FollowedForumInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConcernFeedAggregatorTest {

    @Test
    fun `small forum list paginates across frs pages`() {
        val forums = (1..4).map { FollowedForumInfo(it.toLong(), "forum_$it", level = 10 - it) }

        val p0 = ConcernFeedAggregator.planBatch(forums, cursor = 0, batchSize = 6)
        assertEquals(4, p0.forums.size)
        assertEquals(1, p0.frsPage)
        assertEquals(1, p0.nextCursor)
        assertTrue(p0.hasMore)

        val p1 = ConcernFeedAggregator.planBatch(forums, cursor = p0.nextCursor, batchSize = 6)
        assertEquals(4, p1.forums.size)
        assertEquals(2, p1.frsPage)
        assertEquals(2, p1.nextCursor)
        assertTrue(p1.hasMore)
    }

    @Test
    fun `large forum list batches across forums before advancing frs page`() {
        val forums = (1..10).map { FollowedForumInfo(it.toLong(), "forum_$it", level = 20 - it) }

        val b0 = ConcernFeedAggregator.planBatch(forums, cursor = 0, batchSize = 6)
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L, 6L), b0.forums.map { it.id })
        assertEquals(1, b0.frsPage)

        val b1 = ConcernFeedAggregator.planBatch(forums, cursor = b0.nextCursor, batchSize = 6)
        assertEquals(listOf(7L, 8L, 9L, 10L), b1.forums.map { it.id })
        assertEquals(1, b1.frsPage)

        val b2 = ConcernFeedAggregator.planBatch(forums, cursor = b1.nextCursor, batchSize = 6)
        assertEquals(listOf(1L, 2L, 3L, 4L, 5L, 6L), b2.forums.map { it.id })
        assertEquals(2, b2.frsPage)
    }

    @Test
    fun `empty forum list returns no work and hasMore false`() {
        val plan = ConcernFeedAggregator.planBatch(emptyList(), cursor = 0)
        assertTrue(plan.forums.isEmpty())
        assertFalse(plan.hasMore)
    }

    @Test
    fun `merges threads deduplicated, sorted by lastTimeInt desc, filtering pinned and live`() {
        val t1 = ThreadInfo(threadId = 1L, lastTimeInt = 100, isTop = 0)
        val t2 = ThreadInfo(threadId = 2L, lastTimeInt = 300, isTop = 0)
        val t2Dup = ThreadInfo(threadId = 2L, lastTimeInt = 300, isTop = 0)
        val pinned = ThreadInfo(threadId = 3L, lastTimeInt = 999, isTop = 1)
        val live = ThreadInfo(threadId = 4L, lastTimeInt = 888, ala_info = AlaLiveInfo())
        val blocked = ThreadInfo(threadId = 5L, lastTimeInt = 500, isTop = 0)

        val merged = ConcernFeedAggregator.mergeAndSortThreads(
            threads = listOf(t1, t2, t2Dup, pinned, live, blocked),
            shouldBlock = { it.threadId == 5L },
        )
        assertEquals(listOf(2L, 1L), merged.map { it.threadId })
    }
}
