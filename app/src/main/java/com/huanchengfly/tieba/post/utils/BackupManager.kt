package com.huanchengfly.tieba.post.utils

import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.models.database.Draft
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.litepal.LitePal
import org.litepal.extension.findAll

@Serializable
data class BlockBackup(
    val category: Int = 0,
    val type: Int = 0,
    val keywords: String? = null,
    val username: String? = null,
    val uid: String? = null,
)

@Serializable
data class DraftBackup(
    val hash: String? = null,
    val content: String? = null,
    val threadId: Long = 0L,
    val forumId: Long = 0L,
    val forumName: String? = null,
    val postId: Long = 0L,
    val createTime: Long = 0L,
    val contentPreview: String? = null,
)

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val blocks: List<BlockBackup> = emptyList(),
    val drafts: List<DraftBackup> = emptyList(),
)

data class BackupImportSummary(
    val blocksAdded: Int,
    val draftsAdded: Int,
)

/**
 * 本地 JSON 备份与恢复（仅含屏蔽规则与草稿箱，严格排除账号登录态与敏感凭证）。
 */
object BackupManager {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun serialize(
        blocks: List<Block>,
        drafts: List<Draft>,
        exportedAt: Long = System.currentTimeMillis(),
    ): String {
        val payload = BackupPayload(
            version = 1,
            exportedAt = exportedAt,
            blocks = blocks.map {
                BlockBackup(
                    category = it.category,
                    type = it.type,
                    keywords = it.keywords,
                    username = it.username,
                    uid = it.uid,
                )
            },
            drafts = drafts.map {
                DraftBackup(
                    hash = it.hash,
                    content = it.content,
                    threadId = it.threadId,
                    forumId = it.forumId,
                    forumName = it.forumName,
                    postId = it.postId,
                    createTime = it.createTime,
                    contentPreview = it.contentPreview,
                )
            },
        )
        return json.encodeToString(payload)
    }

    fun deserialize(rawJson: String): Result<BackupPayload> = runCatching {
        json.decodeFromString<BackupPayload>(rawJson)
    }

    fun filterNewBlocks(existing: List<Block>, incoming: List<BlockBackup>): List<BlockBackup> {
        val existingKeys = existing.map {
            BlockBackup(it.category, it.type, it.keywords, it.username, it.uid)
        }.toSet()
        return incoming.distinct().filterNot { it in existingKeys }
    }

    fun filterNewDrafts(existing: List<Draft>, incoming: List<DraftBackup>): List<DraftBackup> {
        val existingHashes = existing.mapNotNull { it.hash }.toSet()
        return incoming
            .filter { !it.hash.isNullOrBlank() && !it.content.isNullOrBlank() }
            .distinctBy { it.hash }
            .filterNot { it.hash in existingHashes }
    }

    fun exportToJson(): String {
        val blocks = LitePal.findAll<Block>()
        val drafts = LitePal.findAll<Draft>()
        return serialize(blocks, drafts)
    }

    fun importFromJson(rawJson: String): Result<BackupImportSummary> = runCatching {
        val payload = deserialize(rawJson).getOrThrow()
        val existingBlocks = LitePal.findAll<Block>()
        val existingDrafts = LitePal.findAll<Draft>()

        val newBlocks = filterNewBlocks(existingBlocks, payload.blocks)
        newBlocks.forEach { b ->
            Block(
                category = b.category,
                type = b.type,
                keywords = b.keywords,
                username = b.username,
                uid = b.uid,
            ).save()
        }

        val newDrafts = filterNewDrafts(existingDrafts, payload.drafts)
        newDrafts.forEach { d ->
            Draft(
                hash = d.hash,
                content = d.content,
                threadId = d.threadId,
                forumId = d.forumId,
                forumName = d.forumName,
                postId = d.postId,
                createTime = if (d.createTime > 0L) d.createTime else System.currentTimeMillis(),
                contentPreview = d.contentPreview,
            ).save()
        }

        if (newBlocks.isNotEmpty()) {
            BlockManager.init()
        }
        BackupImportSummary(blocksAdded = newBlocks.size, draftsAdded = newDrafts.size)
    }
}
