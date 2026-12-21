package com.huanchengfly.tieba.post.update

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme

/**
 * 更新弹窗 / 关于页内联卡片共享的更新说明渲染（版本名 + 可滚动 changelog 正文）。
 */
@Composable
fun UpdateReleaseContent(
    release: GitHubRelease,
    scrollable: Boolean = true,
    maxChangelogHeight: Dp? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = release.name.ifEmpty { release.tagName },
            style = MaterialTheme.typography.body1,
            fontWeight = FontWeight.Bold,
            color = ExtendedTheme.colors.text
        )
        val changelog = release.changelog()
        if (changelog.isNotEmpty() && changelog != release.name && changelog != release.tagName) {
            Spacer(modifier = Modifier.height(8.dp))
            val screenHeightDp = LocalConfiguration.current.screenHeightDp
            val resolvedMaxHeight = maxChangelogHeight
                ?: (screenHeightDp * 0.45f).dp.coerceIn(180.dp, 420.dp)
            val headingColor = ExtendedTheme.colors.text
            val bodyColor = ExtendedTheme.colors.textSecondary
            val formatted = remember(changelog, headingColor, bodyColor) {
                formatReleaseChangelog(changelog, headingColor = headingColor, bodyColor = bodyColor)
            }
            val contentModifier = if (scrollable) {
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = resolvedMaxHeight)
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }
            Box(modifier = contentModifier) {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.body2,
                    color = bodyColor,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
            }
        }
    }
}

private val HEADING_REGEX = Regex("""^#{1,6}\s+(.+)$""")
private val BULLET_REGEX = Regex("""^(\s*)[-*]\s+(.+)$""")
private val MARKDOWN_LINK_REGEX = Regex("""\[([^\]]+)]\([^)]+\)""")
private val INLINE_TOKEN_REGEX = Regex("""(\*\*([^*]+)\*\*|`([^`]+)`)""")

/**
 * 将 GitHub/Codeberg Release Notes 中的常见 Markdown 语法轻量渲染为可读富文本。
 */
internal fun formatReleaseChangelog(
    raw: String,
    headingColor: Color,
    bodyColor: Color,
): AnnotatedString = buildAnnotatedString {
    val lines = raw.replace("\r\n", "\n").trim().lines()
    lines.forEachIndexed { index, rawLine ->
        val line = rawLine.trimEnd()
        val headingMatch = HEADING_REGEX.matchEntire(line.trim())
        val bulletMatch = BULLET_REGEX.matchEntire(line)
        when {
            headingMatch != null -> {
                withStyle(
                    SpanStyle(
                        color = headingColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                    )
                ) {
                    appendInlineMarkdown(headingMatch.groupValues[1], headingColor, bodyColor)
                }
            }
            bulletMatch != null -> {
                val indent = if (bulletMatch.groupValues[1].length >= 2) "  " else ""
                append("${indent}• ")
                appendInlineMarkdown(bulletMatch.groupValues[2], headingColor, bodyColor)
            }
            else -> {
                appendInlineMarkdown(line, headingColor, bodyColor)
            }
        }
        if (index < lines.lastIndex) {
            append('\n')
        }
    }
}

private fun AnnotatedString.Builder.appendInlineMarkdown(
    text: String,
    headingColor: Color,
    bodyColor: Color,
) {
    val cleaned = MARKDOWN_LINK_REGEX.replace(text, "$1")
    var cursor = 0
    for (match in INLINE_TOKEN_REGEX.findAll(cleaned)) {
        if (match.range.first > cursor) {
            append(cleaned.substring(cursor, match.range.first))
        }
        val boldText = match.groups[2]?.value
        val codeText = match.groups[3]?.value
        when {
            boldText != null -> {
                withStyle(SpanStyle(color = headingColor, fontWeight = FontWeight.SemiBold)) {
                    append(boldText)
                }
            }
            codeText != null -> {
                withStyle(
                    SpanStyle(
                        color = headingColor.copy(alpha = 0.88f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    )
                ) {
                    append(codeText)
                }
            }
        }
        cursor = match.range.last + 1
    }
    if (cursor < cleaned.length) {
        append(cleaned.substring(cursor))
    }
}

/**
 * 下载进度条（Downloading 状态共用）。
 */
@Composable
fun UpdateDownloadProgress(downloaded: Long, total: Long) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (total > 0) {
            val progress = (downloaded.toFloat() / total).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = ExtendedTheme.colors.accent,
                backgroundColor = ExtendedTheme.colors.text.copy(alpha = 0.1f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${formatBytes(downloaded)} / ${formatBytes(total)}",
                style = MaterialTheme.typography.caption,
                color = ExtendedTheme.colors.textSecondary,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        } else {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = ExtendedTheme.colors.accent,
                backgroundColor = ExtendedTheme.colors.text.copy(alpha = 0.1f)
            )
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    return "%.1f MB".format(mb)
}
