package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.plainText

data class ThreadSearchHit(
    val floor: Int,
    val authorName: String,
    val snippet: String,
    val dataIndex: Int,
)

/**
 * 帖内搜索工具：支持按关键词（正文、作者、楼中楼，忽略大小写）或纯数字/「#楼层号」直接定位已加载楼层。
 */
object ThreadSearchHelper {
    fun search(
        query: String,
        firstPost: Post?,
        posts: List<Post>,
    ): List<ThreadSearchHit> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()

        val floorQuery = trimmed.removePrefix("#").removeSuffix("楼").toIntOrNull()
        val hits = mutableListOf<ThreadSearchHit>()

        fun checkPost(post: Post, dataIndex: Int) {
            val authorName = post.author?.nameShow?.takeIf { it.isNotBlank() }
                ?: post.author?.name?.takeIf { it.isNotBlank() }
                ?: "匿名吧友"
            val body = post.content.plainText.trim()

            if (floorQuery != null && post.floor == floorQuery) {
                hits.add(
                    ThreadSearchHit(
                        floor = post.floor,
                        authorName = authorName,
                        snippet = body.take(80).ifBlank { "[图片/富文本楼层]" },
                        dataIndex = dataIndex,
                    )
                )
                return
            }

            if (body.contains(trimmed, ignoreCase = true) || authorName.contains(trimmed, ignoreCase = true)) {
                hits.add(
                    ThreadSearchHit(
                        floor = post.floor,
                        authorName = authorName,
                        snippet = buildSnippet(body, trimmed),
                        dataIndex = dataIndex,
                    )
                )
                return
            }

            val matchedSub = post.sub_post_list?.sub_post_list.orEmpty().firstOrNull { sub ->
                sub.content.plainText.contains(trimmed, ignoreCase = true)
            }
            if (matchedSub != null) {
                val subText = matchedSub.content.plainText.trim()
                hits.add(
                    ThreadSearchHit(
                        floor = post.floor,
                        authorName = authorName,
                        snippet = "[楼中楼] " + buildSnippet(subText, trimmed),
                        dataIndex = dataIndex,
                    )
                )
            }
        }

        if (firstPost != null) {
            checkPost(firstPost, dataIndex = -1)
        }
        posts.forEachIndexed { idx, post ->
            if (firstPost == null || post.id != firstPost.id) {
                checkPost(post, dataIndex = idx)
            }
        }
        return hits
    }

    private fun buildSnippet(text: String, query: String): String {
        if (text.isBlank()) return "[无纯文本内容]"
        val idx = text.indexOf(query, ignoreCase = true)
        if (idx < 0) return text.take(80)
        val start = (idx - 20).coerceAtLeast(0)
        val end = (idx + query.length + 45).coerceAtMost(text.length)
        val prefix = if (start > 0) "…" else ""
        val suffix = if (end < text.length) "…" else ""
        return prefix + text.substring(start, end).replace("\n", " ") + suffix
    }
}
