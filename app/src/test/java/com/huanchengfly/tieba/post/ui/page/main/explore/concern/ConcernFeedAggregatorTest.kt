package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.repository.FollowedForumInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConcernFeedAggregatorTest {

    private fun makeForums(count: Int): List<FollowedForumInfo> =
        (1..count).map { FollowedForumInfo(id = it.toLong(), name = "forum_$it", level = 20 - it) }

    @Test
    fun `planBatch splits forums into batches of 5 and advances frsPage across rounds`() {
        val forums = makeForums(12)
        val b0 = ConcernFeedAggregator.planBatch(forums, cursor = 0)
        assertEquals(listOf("forum_1", "forum_2", "forum_3", "forum_4", "forum_5"), b0.forums.map { it.name })
        assertEquals(1, b0.frsPage)
        assertEquals(1, b0.nextCursor)
        assertTrue(b0.hasMore)

        val b2 = ConcernFeedAggregator.planBatch(forums, cursor = 2)
        assertEquals(listOf("forum_11", "forum_12"), b2.forums.map { it.name })
        assertEquals(1, b2.frsPage)
        assertEquals(3, b2.nextCursor)

        val b3 = ConcernFeedAggregator.planBatch(forums, cursor = 3)
        assertEquals(listOf("forum_1", "forum_2", "forum_3", "forum_4", "forum_5"), b3.forums.map { it.name })
        assertEquals(2, b3.frsPage)
    }

    @Test
    fun `refreshStartCursor rotates starting batch across manual refreshes`() {
        assertEquals(0, ConcernFeedAggregator.refreshStartCursor(forumCount = 12, refreshRound = 0))
        assertEquals(1, ConcernFeedAggregator.refreshStartCursor(forumCount = 12, refreshRound = 1))
        assertEquals(2, ConcernFeedAggregator.refreshStartCursor(forumCount = 12, refreshRound = 2))
        assertEquals(0, ConcernFeedAggregator.refreshStartCursor(forumCount = 12, refreshRound = 3))
        assertEquals(0, ConcernFeedAggregator.refreshStartCursor(forumCount = 3, refreshRound = 5))
    }

    @Test
    fun `planBatch handles empty forum list cleanly`() {
        val plan = ConcernFeedAggregator.planBatch(emptyList(), cursor = 0)
        assertTrue(plan.forums.isEmpty())
        assertFalse(plan.hasMore)
    }

    @Test
    fun `mergeAndSortThreads filters top posts, deduplicates, and sorts descending by lastTimeInt`() {
        val tTop = ThreadInfo(threadId = 1L, title = "置顶", isTop = 1, lastTimeInt = 9999)
        val tOld = ThreadInfo(threadId = 2L, title = "旧帖", isTop = 0, lastTimeInt = 100)
        val tNew = ThreadInfo(threadId = 3L, title = "新帖", isTop = 0, lastTimeInt = 500)
        val tDup = ThreadInfo(threadId = 3L, title = "新帖重复", isTop = 0, lastTimeInt = 500)
        val tBlocked = ThreadInfo(threadId = 4L, title = "屏蔽", isTop = 0, lastTimeInt = 800)

        val merged = ConcernFeedAggregator.mergeAndSortThreads(
            threads = listOf(tTop, tOld, tNew, tDup, tBlocked),
            shouldBlock = { it.threadId == 4L },
        )
        assertEquals(listOf(3L, 2L), merged.map { it.threadId })
    }
}
