package com.huanchengfly.tieba.post.utils

import androidx.annotation.VisibleForTesting
import com.huanchengfly.tieba.post.api.models.MessageListBean
import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.SubPostList
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.abstractText
import com.huanchengfly.tieba.post.api.models.protos.plainText
import com.huanchengfly.tieba.post.models.database.Block
import com.huanchengfly.tieba.post.models.database.Block.Companion.getKeywords
import org.litepal.LitePal
import org.litepal.extension.delete
import org.litepal.extension.findAllAsync
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

object BlockManager {
    private val blockList: MutableList<Block> = CopyOnWriteArrayList()
    private val regexCache = ConcurrentHashMap<String, Regex>()
    private val invalidRegexKeys = ConcurrentHashMap.newKeySet<String>()

    val blackList: List<Block>
        get() = blockList.filter { it.category == Block.CATEGORY_BLACK_LIST }

    val whiteList: List<Block>
        get() = blockList.filter { it.category == Block.CATEGORY_WHITE_LIST }

    fun addBlock(block: Block) {
        block.save()
        blockList.add(block)
    }

    fun addBlockAsync(
        block: Block,
        callback: ((Boolean) -> Unit)? = null,
    ) {
        block.saveAsync()
            .listen {
                callback?.invoke(it)
                blockList.add(block)
            }
    }

    fun removeBlock(id: Long) {
        LitePal.delete<Block>(id)
        blockList.removeAll { it.id == id }
    }

    fun init() {
        LitePal.findAllAsync<Block>().listen { blocks ->
            blockList.clear()
            blockList.addAll(blocks)
        }
    }

    @VisibleForTesting
    internal fun setBlocksForTest(blocks: List<Block>) {
        blockList.clear()
        blockList.addAll(blocks)
    }

    private fun normalizeForumName(name: String?): String =
        name?.trim()?.removeSuffix("吧")?.lowercase().orEmpty()

    private fun getOrCompileRegex(pattern: String, ignoreCase: Boolean): Regex? {
        val cacheKey = "${if (ignoreCase) "i:" else "s:"}$pattern"
        if (cacheKey in invalidRegexKeys) return null
        return regexCache.computeIfAbsent(cacheKey) {
            try {
                if (ignoreCase) Regex(pattern, RegexOption.IGNORE_CASE) else Regex(pattern)
            } catch (_: Exception) {
                invalidRegexKeys.add(cacheKey)
                Regex("(?!)")
            }
        }.takeUnless { cacheKey in invalidRegexKeys }
    }

    internal fun matchesSingleToken(token: String, content: String, forumName: String? = null): Boolean {
        val raw = token.trim()
        if (raw.isEmpty()) return false

        var rule = raw
        if (raw.startsWith("@")) {
            val sepIdx = raw.indexOfAny(charArrayOf(':', '：'))
            if (sepIdx > 1 && sepIdx < raw.lastIndex) {
                val targetForum = normalizeForumName(raw.substring(1, sepIdx))
                val actualForum = normalizeForumName(forumName)
                if (targetForum.isEmpty() || actualForum != targetForum) {
                    return false
                }
                rule = raw.substring(sepIdx + 1).trim()
                if (rule.isEmpty()) return false
            }
        }

        if (rule.startsWith("/") && rule.length >= 3) {
            val ignoreCase = rule.endsWith("/i") && rule.length >= 4
            val isRegexLiteral = ignoreCase || rule.endsWith("/")
            if (isRegexLiteral) {
                val pattern = if (ignoreCase) rule.substring(1, rule.length - 2) else rule.substring(1, rule.length - 1)
                if (pattern.isEmpty()) return false
                val compiled = getOrCompileRegex(pattern, ignoreCase) ?: return false
                return compiled.containsMatchIn(content)
            }
        }

        return content.contains(rule)
    }

    private fun matchesKeywordBlock(block: Block, content: String, forumName: String? = null): Boolean {
        if (block.type != Block.TYPE_KEYWORD) return false
        val keywords = block.getKeywords().filter { it.isNotBlank() }
        return keywords.isNotEmpty() && keywords.all { matchesSingleToken(it, content, forumName) }
    }

    private fun matchesUserBlock(block: Block, userId: Long, userName: String?): Boolean {
        if (block.type != Block.TYPE_USER) return false
        val uidMatch = userId > 0L && !block.uid.isNullOrEmpty() && block.uid == userId.toString()
        val nameMatch = !userName.isNullOrEmpty() && !block.username.isNullOrEmpty() && block.username == userName
        return uidMatch || nameMatch
    }

    fun shouldBlock(content: String, forumName: String? = null): Boolean {
        if (content.isEmpty()) return false
        return blackList.any { matchesKeywordBlock(it, content, forumName) } &&
            whiteList.none { matchesKeywordBlock(it, content, forumName) }
    }

    fun shouldBlock(userId: Long = 0L, userName: String? = null): Boolean {
        if (userId <= 0L && userName.isNullOrEmpty()) return false
        return blackList.any { matchesUserBlock(it, userId, userName) } &&
            whiteList.none { matchesUserBlock(it, userId, userName) }
    }

    fun ThreadInfo.shouldBlock(): Boolean {
        val fname = forumName.ifBlank { forumInfo?.name.orEmpty() }.takeIf { it.isNotBlank() }
        return shouldBlock(title, fname) || shouldBlock(abstractText, fname) || shouldBlock(authorId, author?.name)
    }

    fun Post.shouldBlock(forumName: String? = null): Boolean =
        shouldBlock(content.plainText, forumName) || shouldBlock(author_id, author?.name)

    fun SubPostList.shouldBlock(forumName: String? = null): Boolean =
        shouldBlock(content.plainText, forumName) || shouldBlock(author_id, author?.name)

    fun MessageListBean.MessageInfoBean.shouldBlock(): Boolean =
        shouldBlock(content.orEmpty()) || shouldBlock(
            this.replyer?.id?.toLongOrNull() ?: -1,
            this.replyer?.name.orEmpty()
        )

    fun MessageListBean.AgreeBean.shouldBlock(): Boolean =
        shouldBlock(threadInfo?.title.orEmpty()) || shouldBlock(
            agreeer?.id?.toLongOrNull() ?: -1,
            agreeer?.name.orEmpty()
        )
}
