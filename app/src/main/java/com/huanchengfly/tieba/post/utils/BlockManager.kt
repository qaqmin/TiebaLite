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
import java.util.concurrent.CopyOnWriteArrayList

object BlockManager {
    private val blockList: MutableList<Block> = CopyOnWriteArrayList()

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

    private fun matchesKeywordBlock(block: Block, content: String): Boolean {
        if (block.type != Block.TYPE_KEYWORD) return false
        val keywords = block.getKeywords().filter { it.isNotBlank() }
        return keywords.isNotEmpty() && keywords.all { content.contains(it) }
    }

    private fun matchesUserBlock(block: Block, userId: Long, userName: String?): Boolean {
        if (block.type != Block.TYPE_USER) return false
        val uidMatch = userId > 0L && !block.uid.isNullOrEmpty() && block.uid == userId.toString()
        val nameMatch = !userName.isNullOrEmpty() && !block.username.isNullOrEmpty() && block.username == userName
        return uidMatch || nameMatch
    }

    fun shouldBlock(content: String): Boolean {
        if (content.isEmpty()) return false
        return blackList.any { matchesKeywordBlock(it, content) } &&
            whiteList.none { matchesKeywordBlock(it, content) }
    }

    fun shouldBlock(userId: Long = 0L, userName: String? = null): Boolean {
        if (userId <= 0L && userName.isNullOrEmpty()) return false
        return blackList.any { matchesUserBlock(it, userId, userName) } &&
            whiteList.none { matchesUserBlock(it, userId, userName) }
    }

    fun ThreadInfo.shouldBlock(): Boolean =
        shouldBlock(title) || shouldBlock(abstractText) || shouldBlock(authorId, author?.name)

    fun Post.shouldBlock(): Boolean =
        shouldBlock(content.plainText) || shouldBlock(author_id, author?.name)

    fun SubPostList.shouldBlock(): Boolean =
        shouldBlock(content.plainText) || shouldBlock(author_id, author?.name)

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
