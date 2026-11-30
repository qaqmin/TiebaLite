package com.huanchengfly.tieba.post.utils

import java.net.URI

/**
 * 清理贴吧分享/复制链接中的追踪参数，保留核心路由参数（如 kw、kz、pid、cid、pn、see_lz 等）。
 */
object TiebaUrlCleaner {
    private val TRACKING_PARAMS = setOf(
        "share_from",
        "share_source",
        "share_uid",
        "share_id",
        "share",
        "fr",
        "tbclient",
        "unique",
        "st",
        "sfc",
        "client_type",
        "client_version",
        "obj_param2",
        "from_search",
        "has_url_param",
        "is_new_user",
        "mo_device",
        "refer",
    )

    private val URL_REGEX = Regex("https?://[^\\s\\u3000]+")

    fun cleanText(text: String): String {
        if (!text.contains("tieba.baidu.com") && !text.contains("tiebac.baidu.com")) {
            return text
        }
        return URL_REGEX.replace(text) { match ->
            cleanUrl(match.value)
        }
    }

    fun cleanUrl(rawUrl: String): String {
        val uri = runCatching { URI(rawUrl) }.getOrNull() ?: return rawUrl
        val host = uri.host?.lowercase() ?: return rawUrl
        if (host != "tieba.baidu.com" && host != "tiebac.baidu.com" && !host.endsWith(".tieba.baidu.com")) {
            return rawUrl
        }
        val rawQuery = uri.rawQuery ?: return rawUrl
        val keptParams = rawQuery.split("&")
            .filter { it.isNotEmpty() }
            .filterNot { pair ->
                val key = pair.substringBefore("=").lowercase()
                key in TRACKING_PARAMS || key.startsWith("utm_")
            }
        val base = rawUrl.substringBefore("?")
        val fragment = uri.rawFragment?.let { "#$it" }.orEmpty()
        return if (keptParams.isEmpty()) {
            "$base$fragment"
        } else {
            "$base?${keptParams.joinToString("&")}$fragment"
        }
    }
}
