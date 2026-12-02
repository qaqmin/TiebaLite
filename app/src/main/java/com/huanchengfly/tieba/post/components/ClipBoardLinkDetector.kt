package com.huanchengfly.tieba.post.components

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.MainActivityV2
import com.huanchengfly.tieba.post.activities.BaseActivity
import com.huanchengfly.tieba.post.arch.collectIn
import com.huanchengfly.tieba.post.utils.ParsedTiebaLink
import com.huanchengfly.tieba.post.utils.QuickPreviewUtil
import com.huanchengfly.tieba.post.utils.TiebaUrlCleaner
import com.huanchengfly.tieba.post.utils.getClipBoardText
import com.huanchengfly.tieba.post.utils.getClipBoardTimestamp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

open class ClipBoardLink(
    val url: String,
)

class ClipBoardForumLink(
    url: String,
    val forumName: String,
) : ClipBoardLink(url)

class ClipBoardThreadLink(
    url: String,
    val threadId: String,
) : ClipBoardLink(url)

object ClipBoardLinkDetector : Application.ActivityLifecycleCallbacks {
    private val mutablePreviewInfoStateFlow = MutableStateFlow<QuickPreviewUtil.PreviewInfo?>(null)
    val previewInfoStateFlow
        get() = mutablePreviewInfoStateFlow.asStateFlow()

    private var clipBoardHash: String? = null
    private var lastTimestamp: Long = 0L

    private fun updateClipBoardHashCode() {
        clipBoardHash = getClipBoardHash()
    }

    private fun getClipBoardHash(): String {
        return "$clipBoardTimestamp"
    }

    private val clipBoard: String?
        get() {
            val timestamp = System.currentTimeMillis()
            return if (timestamp - lastTimestamp >= 10 * 1000L) {
                lastTimestamp = timestamp
                App.INSTANCE.getClipBoardText()
            } else {
                null
            }
        }

    private val clipBoardTimestamp: Long
        get() = App.INSTANCE.getClipBoardTimestamp()

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}

    override fun onActivityStarted(activity: Activity) {
        activity.window.decorView.post { checkClipBoard(activity) }
    }

    internal fun parseLinkFromText(clipBoardText: String): ClipBoardLink? {
        return when (val parsed = TiebaUrlCleaner.parseTiebaLink(clipBoardText)) {
            is ParsedTiebaLink.Thread -> ClipBoardThreadLink(parsed.cleanUrl, parsed.threadId)
            is ParsedTiebaLink.Forum -> ClipBoardForumLink(parsed.cleanUrl, parsed.forumName)
            is ParsedTiebaLink.Generic -> ClipBoardLink(parsed.cleanUrl)
            null -> null
        }
    }

    override fun onActivityResumed(activity: Activity) {}

    private fun checkClipBoard(activity: Activity) {
        if (activity !is BaseActivity) return
        if (clipBoardHash == getClipBoardHash()) {
            mutablePreviewInfoStateFlow.value = null
            return
        }
        updateClipBoardHashCode()
        val clipBoardText = clipBoard
        val link = clipBoardText?.let { parseLinkFromText(it) }
        if (link != null) {
            if (activity is MainActivityV2) {
                activity.launch {
                    QuickPreviewUtil.getPreviewInfoFlow(
                        activity,
                        link,
                        activity.lifecycle
                    ).collectIn(activity) {
                        mutablePreviewInfoStateFlow.value = it
                    }
                }
            }
        } else {
            mutablePreviewInfoStateFlow.value = null
        }
    }

    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
