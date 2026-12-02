package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import com.huanchengfly.tieba.post.api.models.protos.topicList.NewTopicList
import org.junit.Assert.assertEquals
import org.junit.Test

class HotTopicRankHelperTest {

    @Test
    fun `buildRankedList deduplicates ids, skips blank names, and preserves sequential rank`() {
        val raw = listOf(
            NewTopicList(topic_id = 101L, topic_name = "话题A", topic_tag = 2, discuss_num = 1000L),
            NewTopicList(topic_id = 101L, topic_name = "话题A重复", topic_tag = 2, discuss_num = 999L),
            NewTopicList(topic_id = 102L, topic_name = "   ", topic_tag = 1, discuss_num = 800L),
            NewTopicList(topic_id = 103L, topic_name = "话题B", topic_tag = 1, discuss_num = 500L),
            NewTopicList(topic_id = 104L, topic_name = "话题C", topic_tag = 0, discuss_num = 300L),
        )
        val ranked = HotTopicRankHelper.buildRankedList(raw)
        assertEquals(3, ranked.size)
        assertEquals(listOf(1, 2, 3), ranked.map { it.rank })
        assertEquals(listOf("话题A", "话题B", "话题C"), ranked.map { it.topic.topic_name })
    }

    @Test
    fun `filterTopics filters HOT and NEW while keeping original global rank`() {
        val ranked = HotTopicRankHelper.buildRankedList(
            listOf(
                NewTopicList(topic_id = 1L, topic_name = "热1", topic_tag = 2),
                NewTopicList(topic_id = 2L, topic_name = "普通2", topic_tag = 0),
                NewTopicList(topic_id = 3L, topic_name = "新3", topic_tag = 1),
                NewTopicList(topic_id = 4L, topic_name = "热4", topic_tag = 2),
            )
        )
        val hotOnly = HotTopicRankHelper.filterTopics(ranked, HotTopicFilter.HOT)
        assertEquals(listOf(1, 4), hotOnly.map { it.rank })
        assertEquals(listOf("热1", "热4"), hotOnly.map { it.topic.topic_name })

        val newOnly = HotTopicRankHelper.filterTopics(ranked, HotTopicFilter.NEW)
        assertEquals(listOf(3), newOnly.map { it.rank })
        assertEquals(listOf("新3"), newOnly.map { it.topic.topic_name })
    }
}
