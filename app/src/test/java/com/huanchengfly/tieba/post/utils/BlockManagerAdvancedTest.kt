package com.huanchengfly.tieba.post.utils

import com.huanchengfly.tieba.post.models.database.Block
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockManagerAdvancedTest {

    @After
    fun tearDown() {
        BlockManager.setBlocksForTest(emptyList())
    }

    @Test
    fun `regex keyword rule matches case-insensitively and ignores invalid regex safely`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = """["/代练|广告/i"]"""),
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = """["/[invalid/"]"""),
            )
        )
        assertTrue(BlockManager.shouldBlock("低价游戏代练私聊"))
        assertTrue(BlockManager.shouldBlock("这是一条广告帖"))
        assertFalse(BlockManager.shouldBlock("正常技术讨论帖"))
    }

    @Test
    fun `per-forum rule only triggers in matching forum and combines with regex`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = """["@android:/水贴|求助/i"]"""),
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = """["@steam吧:拼车"]"""),
            )
        )
        assertTrue(BlockManager.shouldBlock("日常水贴一枚", forumName = "android"))
        assertTrue(BlockManager.shouldBlock("日常水贴一枚", forumName = "Android吧"))
        assertFalse(BlockManager.shouldBlock("日常水贴一枚", forumName = "steam"))
        assertTrue(BlockManager.shouldBlock("日区拼车", forumName = "steam"))
        assertFalse(BlockManager.shouldBlock("日区拼车", forumName = "手机"))
    }
}
