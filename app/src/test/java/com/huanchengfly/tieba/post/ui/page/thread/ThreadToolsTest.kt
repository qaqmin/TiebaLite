package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.api.models.protos.PbContent
import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.SubPost
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadToolsTest {

    private fun makePost(id: Long, floor: Int, author: String, text: String, subTexts: List<String> = emptyList()): Post {
        val subs = subTexts.mapIndexed { idx, s ->
            SubPostList(
                id = id * 100 + idx,
                content = listOf(PbContent(type = 0, text = s)),
                author = User(name = "sub_$idx", nameShow = "层主$idx"),
            )
        }
        return Post(
            id = id,
            floor = floor,
            author = User(name = author, nameShow = author),
            content = listOf(PbContent(type = 0, text = text)),
            sub_post_list = if (subs.isNotEmpty()) SubPost(sub_post_list = subs) else null,
        )
    }

    @Test
    fun `suggestFileName sanitizes illegal characters and appends seeLz suffix`() {
        val name = ThreadMarkdownExporter.suggestFileName(12345L, "如何/配置:Android*测试?", seeLz = true)
        assertFalse(name.contains("/"))
        assertFalse(name.contains(":"))
        assertFalse(name.contains("*"))
        assertFalse(name.contains("?"))
        assertTrue(name.endsWith("_只看楼主.md"))
    }

    @Test
    fun `export renders title metadata floors and subposts into markdown`() {
        val first = makePost(1L, 1, "楼主A", "这是主楼内容")
        val second = makePost(2L, 2, "热心吧友", "二楼回复", subTexts = listOf("楼中楼补充"))
        val md = ThreadMarkdownExporter.export(
            threadId = 999L,
            title = "测试标题",
            forumName = "android",
            seeLz = false,
            firstPost = first,
            posts = listOf(first, second),
        )
        assertTrue(md.contains("# 测试标题"))
        assertTrue(md.contains("https://tieba.baidu.com/p/999"))
        assertTrue(md.contains("## 1楼 · 楼主A"))
        assertTrue(md.contains("## 2楼 · 热心吧友"))
        assertTrue(md.contains("> **层主0**：楼中楼补充"))
    }

    @Test
    fun `search matches keywords in body, subposts, and numeric floor jump`() {
        val first = makePost(1L, 1, "楼主", "Android 16 适配指南")
        val p2 = makePost(2L, 2, "路人", "普通水贴", subTexts = listOf("隐藏在楼中楼的 Compose 技巧"))
        val p15 = makePost(15L, 15, "大佬", "十五楼干货")

        val kwHits = ThreadSearchHelper.search("compose", first, listOf(p2, p15))
        assertEquals(1, kwHits.size)
        assertEquals(2, kwHits[0].floor)
        assertTrue(kwHits[0].snippet.contains("[楼中楼]"))

        val floorHits = ThreadSearchHelper.search("15楼", first, listOf(p2, p15))
        assertEquals(1, floorHits.size)
        assertEquals(15, floorHits[0].floor)
        assertEquals(1, floorHits[0].dataIndex)

        assertTrue(ThreadSearchHelper.search("   ", first, listOf(p2, p15)).isEmpty())
    }
}
