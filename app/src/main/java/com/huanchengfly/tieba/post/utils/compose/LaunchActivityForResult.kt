package com.huanchengfly.tieba.post.utils.compose

import android.content.Context
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContract
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.emitGlobalEvent

data class LaunchActivityRequest(
    val requesterId: String,
    val intent: Intent,
)

data class ActivityResult(
    val requesterId: String,
    val resultCode: Int,
    val intent: Intent?,
)

fun launchActivityForResult(
    requesterId: String,
    intent: Intent,
) {
    App.appScope.emitGlobalEvent(GlobalEvent.StartActivityForResult(requesterId, intent))
}

internal object PendingRequesterStore {
    private const val PREF_NAME = "launch_activity_for_result_state"
    private const val KEY_REQUESTER_ID = "pending_requester_id"

    fun save(context: Context, requesterId: String) {
        context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_REQUESTER_ID, requesterId)
            .apply()
    }

    fun consume(context: Context): String? {
        val prefs = context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_REQUESTER_ID, null)
        if (saved != null) {
            prefs.edit().remove(KEY_REQUESTER_ID).apply()
        }
        return saved
    }
}

class LaunchActivityForResult : ActivityResultContract<LaunchActivityRequest, ActivityResult>() {
    private var currentRequesterId: String? = null

    override fun createIntent(context: Context, input: LaunchActivityRequest): Intent {
        currentRequesterId = input.requesterId
        PendingRequesterStore.save(context, input.requesterId)
        return input.intent
    }

    override fun parseResult(
        resultCode: Int,
        intent: Intent?,
    ): ActivityResult {
        val recoveredId = currentRequesterId ?: runCatching {
            PendingRequesterStore.consume(App.INSTANCE)
        }.getOrNull()
        currentRequesterId = null
        return ActivityResult(
            requesterId = recoveredId ?: "",
            resultCode = resultCode,
            intent = intent
        )
    }
}
