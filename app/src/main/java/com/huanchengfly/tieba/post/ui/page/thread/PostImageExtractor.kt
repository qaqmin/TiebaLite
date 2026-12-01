package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.api.models.protos.PbContent

/**
 * 从楼层富文本内容中提取去重后的高清图片链接（优先原图 originSrc -> bigCdnSrc -> cdnSrc -> src）。
 */
object PostImageExtractor {
    fun extractImageUrls(contents: List<PbContent>): List<String> {
        val seen = LinkedHashSet<String>()
        for (item in contents) {
            if (item.type != 3) continue
            val url = listOf(item.originSrc, item.bigCdnSrc, item.cdnSrc, item.src)
                .firstOrNull { it.isNotBlank() }
                ?.trim()
            if (!url.isNullOrEmpty()) {
                seen.add(url)
            }
        }
        return seen.toList()
    }
}
