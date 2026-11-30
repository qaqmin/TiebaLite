package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.repository.FollowedForumInfo

data class ForumBatchPlan(
    val forums: List<FollowedForumInfo>,
    val frsPage: Int,
    val nextCursor: Int,
    val hasMore: Boolean,
)

/**
 * 「动态 → 关注」已关注贴吧聚合流纯逻辑工具：
 * - 分批控并发（默认每批 6 个吧），避免一次性并发过多触发贴吧限流
 * - 当关注吧数 <= BATCH_SIZE 时，分页自动翻到各吧的第 2/3/... 页，保证可继续上拉加载
 * - 当关注吧数 > BATCH_SIZE 时，先按批次轮询各吧第 1 页，全部扫完后再翻第 2 页
 * - 过滤置顶帖（isTop == 1）与直播帖（ala_info != null），按最后回复时间 lastTimeInt 倒序去重混排
 */
object ConcernFeedAggregator {
    const val BATCH_SIZE = 6
    const val MAX_FRS_PAGE = 5

    fun planBatch(
        allForums: List<FollowedForumInfo>,
        cursor: Int,
        batchSize: Int = BATCH_SIZE,
    ): ForumBatchPlan {
        if (allForums.isEmpty() || batchSize <= 0) {
            return ForumBatchPlan(emptyList(), frsPage = 1, nextCursor = 0, hasMore = false)
        }
        val batchesPerRound = (allForums.size + batchSize - 1) / batchSize
        val safeCursor = cursor.coerceAtLeast(0)
        val round = safeCursor / batchesPerRound
        val frsPage = round + 1
        if (frsPage > MAX_FRS_PAGE) {
            return ForumBatchPlan(emptyList(), frsPage = frsPage, nextCursor = safeCursor, hasMore = false)
        }
        val batchIdx = safeCursor % batchesPerRound
        val start = batchIdx * batchSize
        val end = (start + batchSize).coerceAtMost(allForums.size)
        val nextCursor = safeCursor + 1
        val nextRound = nextCursor / batchesPerRound
        val hasMore = (nextRound + 1) <= MAX_FRS_PAGE
        return ForumBatchPlan(
            forums = allForums.subList(start, end),
            frsPage = frsPage,
            nextCursor = nextCursor,
            hasMore = hasMore,
        )
    }

    fun mergeAndSortThreads(
        threads: List<ThreadInfo>,
        shouldBlock: (ThreadInfo) -> Boolean = { false },
    ): List<ThreadInfo> {
        return threads
            .asSequence()
            .filter { it.isTop != 1 }
            .filter { it.ala_info == null }
            .filterNot(shouldBlock)
            .distinctBy { it.threadId }
            .sortedByDescending { it.lastTimeInt }
            .toList()
    }
}
