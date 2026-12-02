package com.huanchengfly.tieba.post.utils

import java.net.URI
import java.net.URLDecoder

sealed interface ParsedTiebaLink {
    val cleanUrl: String

    data class Thread(override val cleanUrl: String, val threadId: String) : ParsedTiebaLink
    data class Forum(override val cleanUrl: String, val forumName: String) : ParsedTiebaLink
    data class Generic(override val cleanUrl: String) : ParsedTiebaLink
}

/**
 * 清理贴吧分享/复制链接中的追踪参数，并从分享文案中可靠解析贴吧/帖子路由。
 */
object TiebaUrlCleaner {
    private val SUPPORTED_HOSTS = setOf(
        "tieba.baidu.com",
        "tiebac.baidu.com",
        "c.tieba.baidu.com",
        "wapp.baidu.com",
        "jump2.bdimg.com",
    )

    private val TRACKING_PARAMS = setOf(
        "share_from",
        "share_source",
        "share_uid",
        "share_id",
        "share_token",
        "share",
        "fr",
        "from",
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
        "bd_source",
        "is_video",
        "share_time",
    )

    private val URL_REGEX = Regex("""https?://[^\s\u3000-\u303F\uFF00-\uFFEF"'<>]+""")
    private val TRAILING_PUNCTUATION = charArrayOf(
        '。', '，', '、', '！', '？', '）', '】', '》', '」', '』',
        '.', ',', '!', '?', ')', ']', '}', ';', ':'
    )
    private val THREAD_PATH_REGEX = Regex("""^/p/(\d+)(?:/.*)?$""")

    fun isTiebaHost(host: String?): Boolean {
        val h = host?.lowercase() ?: return false
        return h in SUPPORTED_HOSTS || h.endsWith(".tieba.baidu.com")
    }

    fun cleanText(text: String): String {
        if (!text.contains("baidu.com") && !text.contains("bdimg.com")) {
            return text
        }
        return URL_REGEX.replace(text) { match ->
            val raw = match.value
            val trimmed = raw.trimEnd(*TRAILING_PUNCTUATION)
            val suffix = raw.substring(trimmed.length)
            cleanUrl(trimmed) + suffix
        }
    }

    fun cleanUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim().trimEnd(*TRAILING_PUNCTUATION)
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return trimmed
        if (!isTiebaHost(uri.host)) {
            return trimmed
        }
        val rawQuery = uri.rawQuery ?: return trimmed
        val keptParams = rawQuery.split("&")
            .filter { it.isNotEmpty() }
            .filterNot { pair ->
                val key = pair.substringBefore("=").lowercase()
                key in TRACKING_PARAMS || key.startsWith("utm_")
            }
        val base = trimmed.substringBefore("?")
        val fragment = uri.rawFragment?.let { "#$it" }.orEmpty()
        return if (keptParams.isEmpty()) {
            "$base$fragment"
        } else {
            "$base?${keptParams.joinToString("&")}$fragment"
        }
    }

    /**
     * 从任意剪贴板分享文案（含中文前后缀、问号参数、jump2/wapp/c.tieba 域名）中提取并解析贴吧链接。
     */
    fun parseTiebaLink(rawText: String): ParsedTiebaLink? {
        if (rawText.isBlank()) return null
        for (match in URL_REGEX.findAll(rawText)) {
            val cleaned = cleanUrl(match.value)
            val uri = runCatching { URI(cleaned) }.getOrNull() ?: continue
            if (!isTiebaHost(uri.host)) continue

            val path = uri.path.orEmpty()
            val threadMatch = THREAD_PATH_REGEX.matchEntire(path)
            if (threadMatch != null) {
                return ParsedTiebaLink.Thread(cleaned, threadMatch.groupValues[1])
            }

            val params = parseQueryParams(uri.rawQuery)
            val tid = params["kz"] ?: params["tid"]
            if (!tid.isNullOrBlank() && tid.all { it.isDigit() }) {
                return ParsedTiebaLink.Thread(cleaned, tid)
            }

            val forum = params["kw"] ?: params["word"]
            if (!forum.isNullOrBlank()) {
                return ParsedTiebaLink.Forum(cleaned, forum)
            }

            return ParsedTiebaLink.Generic(cleaned)
        }
        return null
    }

    private fun parseQueryParams(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrBlank()) return emptyMap()
        val map = LinkedHashMap<String, String>()
        rawQuery.split("&").forEach { pair ->
            if (pair.isEmpty()) return@forEach
            val idx = pair.indexOf('=')
            if (idx > 0) {
                val key = pair.substring(0, idx).lowercase()
                val value = runCatching {
                    URLDecoder.decode(pair.substring(idx + 1), "UTF-8")
                }.getOrDefault(pair.substring(idx + 1))
                if (value.isNotBlank()) {
                    map[key] = value
                }
            }
        }
        return map
    }
}
