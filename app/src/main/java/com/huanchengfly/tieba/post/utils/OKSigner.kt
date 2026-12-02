package com.huanchengfly.tieba.post.utils

import android.content.Context
import android.util.Log
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.SignResultBean
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorCode
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.models.SignDataBean
import com.huanchengfly.tieba.post.models.database.Account
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.lang.ref.WeakReference
import java.util.concurrent.ThreadLocalRandom
import kotlin.properties.Delegates

abstract class IOKSigner(
    context: Context
) {
    private val contextWeakReference: WeakReference<Context> = WeakReference(context)

    val context: Context
        get() = contextWeakReference.get()!!

    abstract suspend fun start(): Boolean

    fun signFlow(signDataBean: SignDataBean): Flow<SignResultBean> {
        return TiebaApi.getInstance()
            .signFlow(signDataBean.forumId, signDataBean.forumName, signDataBean.tbs)
    }

    fun getSignDelay(): Long = OKSignerPolicy.computeDelayMs(context.appPreferences.oksignSlowMode)
}

class SingleAccountSigner(
    context: Context,
    private val account: Account
) : IOKSigner(context) {
    companion object {
        const val TAG = "SingleAccountSigner"
    }

    private val signData: MutableList<SignDataBean> = mutableListOf()
    private var position = 0
    private var successCount = 0
    private var totalCount = 0

    var lastFailure: Throwable? = null

    private var mProgressListener: ProgressListener? = null

    fun setProgressListener(listener: ProgressListener?): SingleAccountSigner {
        mProgressListener = listener
        return this
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override suspend fun start(): Boolean {
        var result = false
        signData.clear()
        var userName by Delegates.notNull<String>()
        var tbs by Delegates.notNull<String>()
        Log.i(TAG, "start")

        AccountUtil.fetchAccountFlow(account).collect { acc ->
            userName = acc.name
            tbs = acc.tbs
        }

        // Collect ALL followed forums via paginated API
        val myUid = AccountUtil.getUid() ?: ""
        val rawForums = mutableListOf<Pair<String?, String?>>()
        var page = 1
        var hasMore = true
        val pageSize = 200

        while (hasMore) {
            try {
                val response = TiebaApi.getInstance()
                    .userLikeForum(uid = myUid, page = page).execute()
                val body = response.body()
                if (body != null) {
                    body.forumList?.forumList?.forEach { forum ->
                        rawForums.add(forum.id to forum.name)
                    }
                    body.commonForumList?.forumList?.forEach { forum ->
                        rawForums.add(forum.id to forum.name)
                    }
                    hasMore = body.hasMore == "1"
                } else {
                    hasMore = false
                }
            } catch (_: Exception) {
                hasMore = false
            }
            page++
            if (rawForums.size >= pageSize * 15) hasMore = false
        }

        val allForums = OKSignerPolicy.deduplicateForums(rawForums)
        Log.i(TAG, "Collected ${allForums.size} forums for signing")

        if (allForums.isEmpty()) {
            OKSignSummaryStore.save(
                context,
                OKSignSummary(
                    total = 0,
                    newlySigned = 0,
                    alreadySigned = 0,
                    retriedSuccess = 0,
                    failedForums = emptyList(),
                    finishedAt = System.currentTimeMillis(),
                )
            )
            withContext(Dispatchers.Main) {
                mProgressListener?.onFinish(false, 0, 0)
            }
            return false
        }

        allForums.forEach {
            signData.add(SignDataBean(it.second, it.first, userName, tbs, false))
        }
        totalCount = signData.size
        successCount = 0
        var newlySignedCount = 0
        var alreadySignedCount = 0
        var retriedSuccessCount = 0
        val failedForums = mutableListOf<String>()

        withContext(Dispatchers.Main) {
            mProgressListener?.onStart(totalCount)
        }

        for ((idx, data) in signData.withIndex()) {
            position = idx
            withContext(Dispatchers.Main) {
                mProgressListener?.onProgressStart(data, position, totalCount)
            }

            var attempt = 0
            var signedBean: SignResultBean? = null
            var finalError: Throwable? = null

            while (attempt <= OKSignerPolicy.MAX_RETRY_PER_FORUM) {
                try {
                    signedBean = signFlow(data).first()
                    finalError = null
                    break
                } catch (e: Throwable) {
                    finalError = e
                    val code = e.getErrorCode()
                    val msg = e.getErrorMessage()
                    if (OKSignerPolicy.isAlreadySignedError(code, msg)) {
                        break
                    }
                    if (attempt < OKSignerPolicy.MAX_RETRY_PER_FORUM && OKSignerPolicy.isRetryableError(code, msg)) {
                        attempt++
                        Log.w(TAG, "Retry signing ${data.forumName} (attempt=$attempt, code=$code, msg=$msg)")
                        delay(OKSignerPolicy.RETRY_DELAY_MS)
                    } else {
                        break
                    }
                }
            }

            if (signedBean != null) {
                result = true
                successCount += 1
                newlySignedCount += 1
                if (attempt > 0) retriedSuccessCount += 1
                withContext(Dispatchers.Main) {
                    mProgressListener?.onProgressFinish(data, signedBean, position, totalCount)
                }
            } else if (finalError != null) {
                val code = finalError.getErrorCode()
                val msg = finalError.getErrorMessage()
                if (OKSignerPolicy.isAlreadySignedError(code, msg)) {
                    result = true
                    successCount += 1
                    alreadySignedCount += 1
                    withContext(Dispatchers.Main) {
                        mProgressListener?.onFailure(position, totalCount, code, "今日已签到")
                    }
                } else {
                    lastFailure = finalError
                    failedForums.add("${data.forumName}吧")
                    withContext(Dispatchers.Main) {
                        mProgressListener?.onFailure(position, totalCount, code, msg)
                    }
                }
            }

            if (idx < signData.lastIndex) {
                delay(getSignDelay())
            }
        }

        OKSignSummaryStore.save(
            context,
            OKSignSummary(
                total = totalCount,
                newlySigned = newlySignedCount,
                alreadySigned = alreadySignedCount,
                retriedSuccess = retriedSuccessCount,
                failedForums = failedForums,
                finishedAt = System.currentTimeMillis(),
            )
        )

        withContext(Dispatchers.Main) {
            mProgressListener?.onFinish(
                failedForums.isEmpty(),
                successCount,
                totalCount
            )
        }

        return result
    }
}

interface ProgressListener {
    fun onStart(
        total: Int
    )

    fun onProgressStart(
        signDataBean: SignDataBean,
        current: Int,
        total: Int
    )

    fun onProgressFinish(
        signDataBean: SignDataBean,
        signResultBean: SignResultBean,
        current: Int,
        total: Int
    )

    fun onFinish(
        success: Boolean,
        signedCount: Int,
        total: Int
    )

    fun onFailure(
        current: Int,
        total: Int,
        errorCode: Int,
        errorMsg: String
    )
}

object OKSignerPolicy {
    const val DEFAULT_DELAY_MS: Long = 2000L
    const val SLOW_MODE_MIN_MS: Int = 3500
    const val SLOW_MODE_MAX_MS: Int = 8000
    const val MAX_FORUMS_LIMIT: Int = 3000
    const val MAX_RETRY_PER_FORUM: Int = 1
    const val RETRY_DELAY_MS: Long = 1500L
    const val ERROR_CODE_ALREADY_SIGNED: Int = 160002

    private val NON_RETRYABLE_CODES = setOf(
        ERROR_CODE_ALREADY_SIGNED,
        1,       // 未登录 / 登录失效
        110001,  // 未登录
        1990055, // 账号未登录
    )

    fun isAlreadySignedError(errorCode: Int, errorMsg: String?): Boolean {
        if (errorCode == ERROR_CODE_ALREADY_SIGNED) return true
        val msg = errorMsg.orEmpty()
        return msg.contains("已经签") || msg.contains("已签到")
    }

    fun isRetryableError(errorCode: Int, errorMsg: String?): Boolean {
        if (isAlreadySignedError(errorCode, errorMsg)) return false
        if (errorCode in NON_RETRYABLE_CODES) return false
        val msg = errorMsg.orEmpty()
        if (msg.contains("登录") || msg.contains("封禁")) return false
        return true
    }

    fun computeDelayMs(slowMode: Boolean, randomInt: (Int, Int) -> Int = { min, max ->
        ThreadLocalRandom.current().nextInt(min, max)
    }): Long {
        return if (slowMode) {
            randomInt(SLOW_MODE_MIN_MS, SLOW_MODE_MAX_MS).toLong()
        } else {
            DEFAULT_DELAY_MS
        }
    }

    fun deduplicateForums(
        rawForums: Iterable<Pair<String?, String?>>,
        maxLimit: Int = MAX_FORUMS_LIMIT,
    ): List<Pair<String, String>> {
        val seenIds = LinkedHashSet<String>()
        val result = ArrayList<Pair<String, String>>()
        for ((id, name) in rawForums) {
            val safeId = id?.trim().orEmpty()
            val safeName = name?.trim().orEmpty()
            if (safeId.isEmpty() || safeName.isEmpty()) continue
            if (seenIds.add(safeId)) {
                result.add(safeId to safeName)
                if (result.size >= maxLimit) break
            }
        }
        return result
    }
}
