package com.huanchengfly.tieba.post.ui.page.settings.about

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.AlertDialog
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.huanchengfly.tieba.post.models.database.Draft
import com.huanchengfly.tieba.post.toastShort
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import org.litepal.LitePal
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DraftPage(
    navigator: NavHostController,
) {
    val context = LocalContext.current
    var drafts by remember {
        mutableStateOf(
            try {
                val all = LitePal.order("createTime desc").find(Draft::class.java)
                all.filter { it.content.isNullOrBlank() }
                    .mapNotNull { it.hash }
                    .forEach { h -> LitePal.deleteAll(Draft::class.java, "hash = ?", h) }
                all.filterNot { it.content.isNullOrBlank() }
            } catch (_: Exception) {
                emptyList()
            }
        )
    }
    var showClearAllDialog by remember { mutableStateOf(false) }

    if (showClearAllDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllDialog = false },
            backgroundColor = ExtendedTheme.colors.windowBackground,
            title = {
                Text(
                    text = "清空全部草稿？",
                    color = ExtendedTheme.colors.text,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = "将永久删除全部 ${drafts.size} 条本地草稿，此操作不可撤销。",
                    color = ExtendedTheme.colors.textSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearAllDialog = false
                        runCatching {
                            LitePal.deleteAll(Draft::class.java)
                            drafts = emptyList()
                            context.toastShort("已清空草稿箱")
                        }.onFailure {
                            context.toastShort("清空失败")
                        }
                    }
                ) {
                    Text("确认清空", color = ExtendedTheme.colors.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllDialog = false }) {
                    Text("取消", color = ExtendedTheme.colors.textSecondary)
                }
            },
        )
    }

    MyScaffold(
        topBar = {
            TitleCentredToolbar(
                title = {
                    Text(
                        text = if (drafts.isEmpty()) "草稿箱" else "草稿箱 (${drafts.size})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.h6
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navigator.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (drafts.isNotEmpty()) {
                        IconButton(onClick = { showClearAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = "清空全部草稿",
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        if (drafts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "暂无草稿",
                    color = ExtendedTheme.colors.textSecondary,
                    fontSize = 16.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(drafts, key = { it.hash ?: it.hashCode().toString() }) { draft ->
                    DraftItem(
                        draft = draft,
                        onClick = {
                            val hasMeta = draft.forumId > 0 && draft.threadId > 0
                            if (hasMeta) {
                                val navigate = if (draft.postId > 0) {
                                    "thread/${draft.threadId}?postId=${draft.postId}&scrollToReply=true"
                                } else {
                                    "thread/${draft.threadId}"
                                }
                                navigator.navigate(navigate)
                            } else {
                                copyDraftText(context, draft.content)
                                context.toastShort("旧草稿不含帖子上下文，内容已复制到剪贴板")
                            }
                        },
                        onCopy = {
                            copyDraftText(context, draft.content)
                            context.toastShort("草稿内容已复制")
                        },
                        onDelete = {
                            try {
                                LitePal.deleteAll(Draft::class.java, "hash = ?", draft.hash)
                                drafts = LitePal.order("createTime desc").find(Draft::class.java)
                                context.toastShort("已删除")
                            } catch (_: Exception) {
                                context.toastShort("删除失败")
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun copyDraftText(context: Context, content: String?) {
    val text = content?.takeIf { it.isNotEmpty() } ?: return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("draft", text))
}

@Composable
private fun DraftItem(
    draft: Draft,
    onClick: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
) {
    val rawContent = draft.content.orEmpty()
    val charCount = rawContent.length
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        backgroundColor = ExtendedTheme.colors.text.copy(alpha = 0.04f),
        elevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                val forumNameValue = draft.forumName
                if (!forumNameValue.isNullOrEmpty()) {
                    Text(
                        text = "${forumNameValue}吧",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = ExtendedTheme.colors.accent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    draft.contentPreview.ifNullOrEmpty { rawContent.take(200) } ?: "草稿",
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    color = ExtendedTheme.colors.text
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${formatTime(draft.createTime)} · ${charCount} 字",
                    fontSize = 11.sp,
                    color = ExtendedTheme.colors.textSecondary.copy(alpha = 0.7f)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onCopy) {
                Icon(
                    Icons.Rounded.ContentCopy,
                    contentDescription = "复制草稿",
                    tint = ExtendedTheme.colors.textSecondary,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Rounded.Delete,
                    contentDescription = "删除草稿",
                    tint = ExtendedTheme.colors.textSecondary,
                )
            }
        }
    }
}

private fun formatTime(time: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - time
    return when {
        diff < 60_000 -> "刚刚"
        diff < 3600_000 -> "${diff / 60_000} 分钟前"
        diff < 86400_000 -> "${diff / 3600_000} 小时前"
        else -> SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(time))
    }
}

private fun String?.ifNullOrEmpty(default: () -> String?): String? {
    return if (this.isNullOrEmpty()) default() else this
}
