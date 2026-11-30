package com.huanchengfly.tieba.post.utils

import com.huanchengfly.tieba.post.models.database.Block
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BlockManagerTest {

    @Before
    fun setUp() {
        BlockManager.setBlocksForTest(emptyList())
    }

    @After
    fun tearDown() {
        BlockManager.setBlocksForTest(emptyList())
    }

    @Test
    fun `keyword blacklist blocks matching content and ignores non-matching`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"广告\",\"推广\"]")
            )
        )
        assertTrue(BlockManager.shouldBlock("这是一条广告推广帖"))
        assertFalse(BlockManager.shouldBlock("这是一条普通广告"))
        assertFalse(BlockManager.shouldBlock("正常讨论内容"))
    }

    @Test
    fun `keyword whitelist overrides blacklist`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"抽奖\"]"),
                Block(category = Block.CATEGORY_WHITE_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"官方抽奖\"]"),
            )
        )
        assertTrue(BlockManager.shouldBlock("私人抽奖贴"))
        assertFalse(BlockManager.shouldBlock("官方抽奖活动"))
    }

    @Test
    fun `empty or blank keyword rule never blocks all content`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[]"),
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"   \"]"),
            )
        )
        assertFalse(BlockManager.shouldBlock("任何正常帖子都不该被空规则误伤"))
    }

    @Test
    fun `user blacklist matches uid or username without matching null or zero`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_USER, uid = "12345", username = "spam_bot"),
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_USER, uid = null, username = null),
            )
        )
        assertTrue(BlockManager.shouldBlock(userId = 12345L, userName = "other"))
        assertTrue(BlockManager.shouldBlock(userId = 999L, userName = "spam_bot"))
        assertFalse(BlockManager.shouldBlock(userId = 0L, userName = null))
        assertFalse(BlockManager.shouldBlock(userId = 999L, userName = null))
        assertFalse(BlockManager.shouldBlock(userId = 999L, userName = "normal_user"))
    }

    @Test
    fun `user whitelist overrides blacklist`() {
        BlockManager.setBlocksForTest(
            listOf(
                Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_USER, uid = "10086", username = "tester"),
                Block(category = Block.CATEGORY_WHITE_LIST, type = Block.TYPE_USER, uid = "10086", username = "tester"),
            )
        )
        assertFalse(BlockManager.shouldBlock(userId = 10086L, userName = "tester"))
    }
}
