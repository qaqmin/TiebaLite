package com.huanchengfly.tieba.post.utils

import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.models.database.Draft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupManagerTest {

    @Test
    fun `round trip serializes and deserializes blocks and drafts`() {
        val blocks = listOf(
            Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"推广\"]"),
            Block(category = Block.CATEGORY_WHITE_LIST, type = Block.TYPE_USER, uid = "12345", username = "tester"),
        )
        val drafts = listOf(
            Draft(
                hash = "h_1",
                content = "草稿正文",
                threadId = 1001L,
                forumId = 2002L,
                forumName = "android",
                postId = 3003L,
                createTime = 1700000000000L,
                contentPreview = "草稿正文",
            )
        )
        val raw = BackupManager.serialize(blocks, drafts, exportedAt = 1700000000000L)
        val decoded = BackupManager.deserialize(raw).getOrThrow()

        assertEquals(1, decoded.version)
        assertEquals(2, decoded.blocks.size)
        assertEquals("12345", decoded.blocks[1].uid)
        assertEquals(1, decoded.drafts.size)
        assertEquals("草稿正文", decoded.drafts[0].content)
    }

    @Test
    fun `deserialize handles unknown fields and rejects invalid json`() {
        val futureJson = """{"version":2,"futureField":"ok","blocks":[],"drafts":[]}"""
        val decoded = BackupManager.deserialize(futureJson)
        assertTrue(decoded.isSuccess)

        val broken = BackupManager.deserialize("{not-json")
        assertTrue(broken.isFailure)
    }

    @Test
    fun `deduplicates existing blocks and drafts on import`() {
        val existingBlocks = listOf(
            Block(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"广告\"]")
        )
        val incomingBlocks = listOf(
            BlockBackup(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_KEYWORD, keywords = "[\"广告\"]"),
            BlockBackup(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_USER, uid = "888", username = "bot"),
            BlockBackup(category = Block.CATEGORY_BLACK_LIST, type = Block.TYPE_USER, uid = "888", username = "bot"),
        )
        val newBlocks = BackupManager.filterNewBlocks(existingBlocks, incomingBlocks)
        assertEquals(1, newBlocks.size)
        assertEquals("888", newBlocks[0].uid)

        val existingDrafts = listOf(Draft(hash = "h1", content = "old"))
        val incomingDrafts = listOf(
            DraftBackup(hash = "h1", content = "old"),
            DraftBackup(hash = "h2", content = "new content"),
            DraftBackup(hash = "", content = "ignored"),
        )
        val newDrafts = BackupManager.filterNewDrafts(existingDrafts, incomingDrafts)
        assertEquals(1, newDrafts.size)
        assertEquals("h2", newDrafts[0].hash)
    }
}
