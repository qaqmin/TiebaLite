package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.api.models.protos.Post
import com.huanchengfly.tieba.post.api.models.protos.plainText

/**
 * 将当前已加载的贴子内容（整帖或只看楼主）导出为可读 Markdown 文本。
 */
object ThreadMarkdownExporter {
    private val ILLEGAL_FILENAME_CHARS = Regex("""[\\/:*?"<>|\r\n\t]+""")

    fun suggestFileName(threadId: Long, title: String, seeLz: Boolean): String {
        val cleanedTitle = title
            .replace(ILLEGAL_FILENAME_CHARS, "_")
            .trim('_')
            .take(36)
        val suffix = if (seeLz) "_只看楼主" else ""
        return if (cleanedTitle.isNotEmpty()) {
            "TiebaLite_${threadId}_${cleanedTitle}${suffix}.md"
        } else {
            "TiebaLite_${threadId}${suffix}.md"
        }
    }

    fun export(
        threadId: Long,
        title: String,
        forumName: String?,
        seeLz: Boolean,
        firstPost: Post?,
        posts: List<Post>,
    ): String = buildString {
        val displayTitle = title.ifBlank { "贴吧帖子 #$threadId" }
        appendLine("# $displayTitle")
        appendLine()
        appendLine("> - 贴吧：${forumName?.takeIf { it.isNotBlank() } ?: "未知贴吧"}")
        appendLine("> - 链接：https://tieba.baidu.com/p/$threadId")
        appendLine("> - 模式：${if (seeLz) "只看楼主" else "全部已加载楼层"}")
        appendLine()

        val ordered = buildList {
            if (firstPost != null) add(firstPost)
            posts.forEach { p ->
                if (firstPost == null || p.id != firstPost.id) add(p)
            }
        }

        ordered.forEach { post ->
            val authorName = post.author?.nameShow?.takeIf { it.isNotBlank() }
                ?: post.author?.name?.takeIf { it.isNotBlank() }
                ?: "匿名吧友"
            appendLine("---")
            appendLine()
            appendLine("## ${post.floor}楼 · $authorName")
            appendLine()
            val body = post.content.plainText.trim()
            if (body.isNotEmpty()) {
                appendLine(body)
                appendLine()
            }
            val subList = post.sub_post_list?.sub_post_list.orEmpty()
            if (subList.isNotEmpty()) {
                subList.forEach { sub ->
                    val subAuthor = sub.author?.nameShow?.takeIf { it.isNotBlank() }
                        ?: sub.author?.name?.takeIf { it.isNotBlank() }
                        ?: "匿名"
                    val subBody = sub.content.plainText.trim().replace("\n", " ")
                    if (subBody.isNotEmpty()) {
                        appendLine("> **$subAuthor**：$subBody")
                    }
                }
                appendLine()
            }
        }
    }
}
