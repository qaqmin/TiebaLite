package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.App
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.AgreeBean
import com.huanchengfly.tieba.post.api.models.protos.ThreadInfo
import com.huanchengfly.tieba.post.api.models.protos.updateAgreeStatus
import com.huanchengfly.tieba.post.api.models.protos.userLike.ConcernData
import com.huanchengfly.tieba.post.api.models.protos.userLike.UserLikeResponse
import com.huanchengfly.tieba.post.api.retrofit.exception.getErrorMessage
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.CommonUiEvent
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.repository.FollowedForumsRepository
import com.huanchengfly.tieba.post.utils.BlockManager.shouldBlock
import com.huanchengfly.tieba.post.utils.appPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

enum class ConcernMode {
    FORUMS,
    USERS,
}

data class ConcernModeSnapshot(
    val data: ImmutableList<ConcernData> = persistentListOf(),
    val hasMore: Boolean = true,
    val nextPageTag: String = "",
    val forumCursor: Int = 0,
    val loaded: Boolean = false,
)

@Stable
@HiltViewModel
class ConcernViewModel @Inject constructor() :
    BaseViewModel<ConcernUiIntent, ConcernPartialChange, ConcernUiState, ConcernUiEvent>() {
    override fun createInitialState(): ConcernUiState = ConcernUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<ConcernUiIntent, ConcernPartialChange, ConcernUiState> =
        ExplorePartialChangeProducer

    override fun dispatchEvent(partialChange: ConcernPartialChange): UiEvent? =
        when (partialChange) {
            is ConcernPartialChange.Refresh.Failure -> CommonUiEvent.Toast(partialChange.error.getErrorMessage())
            is ConcernPartialChange.LoadMore.Failure -> CommonUiEvent.Toast(partialChange.error.getErrorMessage())
            is ConcernPartialChange.Refresh.Success -> {
                if (partialChange.manualRefresh && partialChange.data.isNotEmpty()) {
                    CommonUiEvent.Toast("已更新 ${partialChange.data.size} 条动态")
                } else {
                    null
                }
            }
            else -> null
        }

    private object ExplorePartialChangeProducer : PartialChangeProducer<ConcernUiIntent, ConcernPartialChange, ConcernUiState> {
        private const val MAX_CONCURRENT_FORUM_REQUESTS = 5
        private const val SINGLE_FORUM_TIMEOUT_MS = 3_000L
        private const val USER_LIKE_TIMEOUT_MS = 6_000L

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ConcernUiIntent>): Flow<ConcernPartialChange> =
            merge(
                // SwitchMode 与 Refresh 走同一条 flatMapLatest：切 Tab 或重新下拉立即取消未完成的旧请求，消除连接池争抢与竞态覆盖
                intentFlow
                    .filter { it is ConcernUiIntent.SwitchMode || it is ConcernUiIntent.Refresh }
                    .flatMapLatest { intent ->
                        when (intent) {
                            is ConcernUiIntent.SwitchMode -> intent.producePartialChange()
                            is ConcernUiIntent.Refresh -> intent.producePartialChange()
                            else -> flowOf()
                        }
                    },
                intentFlow.filterIsInstance<ConcernUiIntent.LoadMore>().flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ConcernUiIntent.Agree>().flatMapConcat { it.producePartialChange() },
            )

        private fun ConcernUiIntent.SwitchMode.producePartialChange(): Flow<ConcernPartialChange> {
            // 若目标 Tab 已有缓存，立即 0ms 切换展示，不再清空重拉；首次进入空 Tab 时再发网络请求
            if (hasCachedData) {
                return flowOf(ConcernPartialChange.SwitchMode(mode, restoreCache = true))
            }
            return when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(
                    cursor = 0,
                    isRefresh = true,
                    modeOverride = mode,
                    manualRefresh = false,
                    refreshRound = 0,
                )
                ConcernMode.USERS -> fetchUserLikeRefresh(modeOverride = mode, manualRefresh = false)
            }
        }

        private fun ConcernUiIntent.Refresh.producePartialChange(): Flow<ConcernPartialChange> =
            when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(
                    cursor = 0,
                    isRefresh = true,
                    modeOverride = null,
                    manualRefresh = manualRefresh,
                    refreshRound = refreshRound,
                )
                ConcernMode.USERS -> fetchUserLikeRefresh(modeOverride = null, manualRefresh = manualRefresh)
            }

        private fun ConcernUiIntent.LoadMore.producePartialChange(): Flow<ConcernPartialChange> =
            when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(
                    cursor = forumCursor,
                    isRefresh = false,
                    modeOverride = null,
                    manualRefresh = false,
                    refreshRound = 0,
                )
                ConcernMode.USERS -> fetchUserLikeLoadMore(pageTag)
            }

        private fun fetchFollowedForumsBatch(
            cursor: Int,
            isRefresh: Boolean,
            modeOverride: ConcernMode?,
            manualRefresh: Boolean,
            refreshRound: Int,
        ): Flow<ConcernPartialChange> = flow {
            if (modeOverride != null) {
                emit(ConcernPartialChange.SwitchMode(modeOverride, restoreCache = false))
            }
            emit(if (isRefresh) ConcernPartialChange.Refresh.Start else ConcernPartialChange.LoadMore.Start)

            val forums = FollowedForumsRepository.ensureLoadedForums(forceRefresh = manualRefresh)
            val effectiveCursor = if (isRefresh) {
                ConcernFeedAggregator.refreshStartCursor(forums.size, refreshRound)
            } else {
                cursor
            }
            val plan = ConcernFeedAggregator.planBatch(forums, effectiveCursor)
            if (plan.forums.isEmpty()) {
                if (isRefresh) {
                    emit(
                        ConcernPartialChange.Refresh.Success(
                            targetMode = ConcernMode.FORUMS,
                            data = emptyList(),
                            hasMore = false,
                            nextPageTag = "",
                            nextForumCursor = plan.nextCursor,
                            manualRefresh = manualRefresh,
                            nextRefreshRound = if (manualRefresh) refreshRound + 1 else refreshRound,
                        )
                    )
                } else {
                    emit(
                        ConcernPartialChange.LoadMore.Success(
                            targetMode = ConcernMode.FORUMS,
                            data = emptyList(),
                            hasMore = false,
                            nextPageTag = "",
                            nextForumCursor = plan.nextCursor,
                        )
                    )
                }
                return@flow
            }

            val semaphore = Semaphore(MAX_CONCURRENT_FORUM_REQUESTS)
            val collectedThreads = coroutineScope {
                plan.forums.map { forum ->
                    async(Dispatchers.IO) {
                        semaphore.withPermit {
                            withTimeoutOrNull(SINGLE_FORUM_TIMEOUT_MS) {
                                runCatching {
                                    val resp = TiebaApi.getInstance()
                                        .frsPage(forum.name, plan.frsPage, loadType = 1, sortType = 0)
                                        .first()
                                    val data = resp.data_ ?: return@runCatching emptyList<ThreadInfo>()
                                    val usersById = data.user_list.associateBy { it.id }
                                    data.thread_list.map { thread ->
                                        thread.copy(
                                            author = usersById[thread.authorId] ?: thread.author,
                                            forumId = if (thread.forumId != 0L) thread.forumId else forum.id,
                                            forumName = thread.forumName.ifBlank { forum.name },
                                        )
                                    }
                                }.getOrDefault(emptyList())
                            }.orEmpty()
                        }
                    }
                }.awaitAll().flatten()
            }

            val blockVideo = App.INSTANCE.appPreferences.blockVideo
            val merged = ConcernFeedAggregator.mergeAndSortThreads(
                threads = collectedThreads,
                shouldBlock = { t -> (blockVideo && t.videoInfo != null) || t.shouldBlock() },
            ).map { thread ->
                ConcernData(recommendType = 1, threadList = thread)
            }

            if (isRefresh) {
                emit(
                    ConcernPartialChange.Refresh.Success(
                        targetMode = ConcernMode.FORUMS,
                        data = merged,
                        hasMore = plan.hasMore,
                        nextPageTag = "",
                        nextForumCursor = plan.nextCursor,
                        manualRefresh = manualRefresh,
                        nextRefreshRound = if (manualRefresh) refreshRound + 1 else 1,
                    )
                )
            } else {
                emit(
                    ConcernPartialChange.LoadMore.Success(
                        targetMode = ConcernMode.FORUMS,
                        data = merged,
                        hasMore = plan.hasMore,
                        nextPageTag = "",
                        nextForumCursor = plan.nextCursor,
                    )
                )
            }
        }
            .flowOn(Dispatchers.IO)
            .catch { error ->
                emit(
                    if (isRefresh) ConcernPartialChange.Refresh.Failure(error)
                    else ConcernPartialChange.LoadMore.Failure(error)
                )
            }

        private fun fetchUserLikeRefresh(
            modeOverride: ConcernMode?,
            manualRefresh: Boolean,
        ): Flow<ConcernPartialChange> = flow {
            if (modeOverride != null) {
                emit(ConcernPartialChange.SwitchMode(modeOverride, restoreCache = false))
            }
            emit(ConcernPartialChange.Refresh.Start)
            val response = withTimeoutOrNull(USER_LIKE_TIMEOUT_MS) {
                TiebaApi.getInstance()
                    .userLikeFlow("", App.INSTANCE.appPreferences.userLikeLastRequestUnix, 1)
                    .first()
            }
            if (response == null) {
                emit(
                    ConcernPartialChange.Refresh.Failure(
                        IllegalStateException("请求超时，请稍后重试")
                    )
                )
                return@flow
            }
            App.INSTANCE.appPreferences.userLikeLastRequestUnix = response.data_?.requestUnix ?: 0L
            emit(
                ConcernPartialChange.Refresh.Success(
                    targetMode = ConcernMode.USERS,
                    data = response.toData(),
                    hasMore = response.data_?.hasMore == 1,
                    nextPageTag = response.data_?.pageTag ?: "",
                    nextForumCursor = 0,
                    manualRefresh = manualRefresh,
                )
            )
        }
            .flowOn(Dispatchers.IO)
            .catch { emit(ConcernPartialChange.Refresh.Failure(it)) }

        private fun fetchUserLikeLoadMore(pageTag: String): Flow<ConcernPartialChange> =
            TiebaApi.getInstance().userLikeFlow(pageTag, App.INSTANCE.appPreferences.userLikeLastRequestUnix, 2)
                .map<UserLikeResponse, ConcernPartialChange> {
                    ConcernPartialChange.LoadMore.Success(
                        targetMode = ConcernMode.USERS,
                        data = it.toData(),
                        hasMore = it.data_?.hasMore == 1,
                        nextPageTag = it.data_?.pageTag ?: "",
                        nextForumCursor = 0,
                    )
                }
                .onStart { emit(ConcernPartialChange.LoadMore.Start) }
                .catch { emit(ConcernPartialChange.LoadMore.Failure(error = it)) }

        private fun ConcernUiIntent.Agree.producePartialChange(): Flow<ConcernPartialChange.Agree> =
            TiebaApi.getInstance().opAgreeFlow(
                threadId.toString(), postId.toString(), hasAgree, objType = 3
            ).map<AgreeBean, ConcernPartialChange.Agree> { ConcernPartialChange.Agree.Success(threadId, hasAgree xor 1) }
                .catch { emit(ConcernPartialChange.Agree.Failure(threadId, hasAgree, it)) }
                .onStart { emit(ConcernPartialChange.Agree.Start(threadId, hasAgree xor 1)) }

        private fun UserLikeResponse.toData(): List<ConcernData> {
            return data_?.threadInfo ?: emptyList()
        }
    }
}

sealed interface ConcernUiIntent : UiIntent {
    data class SwitchMode(
        val mode: ConcernMode,
        val hasCachedData: Boolean = false,
    ) : ConcernUiIntent

    data class Refresh(
        val mode: ConcernMode = ConcernMode.FORUMS,
        val manualRefresh: Boolean = false,
        val refreshRound: Int = 0,
    ) : ConcernUiIntent

    data class LoadMore(
        val pageTag: String,
        val mode: ConcernMode = ConcernMode.FORUMS,
        val forumCursor: Int = 0,
    ) : ConcernUiIntent

    data class Agree(
        val threadId: Long,
        val postId: Long,
        val hasAgree: Int,
    ) : ConcernUiIntent
}

internal fun List<ConcernData>.distinctById(): ImmutableList<ConcernData> {
    return distinctBy {
        "${it.recommendType}_${it.postData?.id}_${it.threadList?.id}"
    }.toImmutableList()
}

sealed interface ConcernPartialChange : PartialChange<ConcernUiState> {
    data class SwitchMode(
        val mode: ConcernMode,
        val restoreCache: Boolean,
    ) : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState {
            val savedState = oldState.saveCurrentSnapshot()
            val targetSnapshot = savedState.snapshotFor(mode)
            return if (restoreCache && targetSnapshot.loaded) {
                savedState.copy(
                    mode = mode,
                    data = targetSnapshot.data,
                    hasMore = targetSnapshot.hasMore,
                    nextPageTag = targetSnapshot.nextPageTag,
                    forumCursor = targetSnapshot.forumCursor,
                    isRefreshing = false,
                    isLoadingMore = false,
                )
            } else {
                savedState.copy(
                    mode = mode,
                    data = persistentListOf(),
                    isRefreshing = true,
                    isLoadingMore = false,
                    hasMore = true,
                    nextPageTag = "",
                    forumCursor = 0,
                )
            }
        }
    }

    sealed class Agree private constructor() : ConcernPartialChange {
        private fun List<ConcernData>.updateAgreeStatus(
            threadId: Long,
            hasAgree: Int,
        ): ImmutableList<ConcernData> {
            return map {
                val threadInfo = it.threadList
                if (threadInfo == null) it
                else it.copy(
                    threadList = if (threadInfo.threadId == threadId) {
                        threadInfo.updateAgreeStatus(hasAgree)
                    } else {
                        threadInfo
                    }
                )
            }.toImmutableList()
        }

        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                is Start -> oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
                is Success -> oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
                is Failure -> oldState.copy(data = oldState.data.updateAgreeStatus(threadId, hasAgree))
            }

        data class Start(val threadId: Long, val hasAgree: Int) : Agree()
        data class Success(val threadId: Long, val hasAgree: Int) : Agree()
        data class Failure(val threadId: Long, val hasAgree: Int, val error: Throwable) : Agree()
    }

    sealed class Refresh private constructor() : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                Start -> oldState.copy(isRefreshing = true)
                is Success -> {
                    val deduped = data.distinctById()
                    val snapshot = ConcernModeSnapshot(
                        data = deduped,
                        hasMore = hasMore,
                        nextPageTag = nextPageTag,
                        forumCursor = nextForumCursor,
                        loaded = true,
                    )
                    val updated = oldState.withSnapshot(targetMode, snapshot)
                    if (updated.mode != targetMode) {
                        updated.copy(isRefreshing = false)
                    } else {
                        updated.copy(
                            isRefreshing = false,
                            data = deduped,
                            hasMore = hasMore,
                            nextPageTag = nextPageTag,
                            forumCursor = nextForumCursor,
                            forumRefreshRound = nextRefreshRound ?: updated.forumRefreshRound,
                        )
                    }
                }
                is Failure -> oldState.copy(isRefreshing = false)
            }

        data object Start : Refresh()

        data class Success(
            val targetMode: ConcernMode,
            val data: List<ConcernData>,
            val hasMore: Boolean,
            val nextPageTag: String,
            val nextForumCursor: Int = 0,
            val manualRefresh: Boolean = false,
            val nextRefreshRound: Int? = null,
        ) : Refresh()

        data class Failure(val error: Throwable) : Refresh()
    }

    sealed class LoadMore private constructor() : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                Start -> oldState.copy(isLoadingMore = true)
                is Success -> {
                    if (oldState.mode != targetMode) {
                        oldState.copy(isLoadingMore = false)
                    } else {
                        val merged = (oldState.data + data).distinctById()
                        val snapshot = ConcernModeSnapshot(
                            data = merged,
                            hasMore = hasMore,
                            nextPageTag = nextPageTag,
                            forumCursor = nextForumCursor,
                            loaded = true,
                        )
                        oldState.withSnapshot(targetMode, snapshot).copy(
                            isLoadingMore = false,
                            data = merged,
                            hasMore = hasMore,
                            nextPageTag = nextPageTag,
                            forumCursor = nextForumCursor,
                        )
                    }
                }
                is Failure -> oldState.copy(isLoadingMore = false)
            }

        data object Start : LoadMore()

        data class Success(
            val targetMode: ConcernMode,
            val data: List<ConcernData>,
            val hasMore: Boolean,
            val nextPageTag: String,
            val nextForumCursor: Int = 0,
        ) : LoadMore()

        data class Failure(val error: Throwable) : LoadMore()
    }
}

data class ConcernUiState(
    val mode: ConcernMode = ConcernMode.FORUMS,
    val isRefreshing: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = true,
    val nextPageTag: String = "",
    val forumCursor: Int = 0,
    val forumRefreshRound: Int = 0,
    val data: ImmutableList<ConcernData> = persistentListOf(),
    val forumsSnapshot: ConcernModeSnapshot = ConcernModeSnapshot(),
    val usersSnapshot: ConcernModeSnapshot = ConcernModeSnapshot(),
) : UiState {
    fun snapshotFor(target: ConcernMode): ConcernModeSnapshot =
        if (target == ConcernMode.FORUMS) forumsSnapshot else usersSnapshot

    fun withSnapshot(target: ConcernMode, snapshot: ConcernModeSnapshot): ConcernUiState =
        if (target == ConcernMode.FORUMS) copy(forumsSnapshot = snapshot) else copy(usersSnapshot = snapshot)

    fun saveCurrentSnapshot(): ConcernUiState {
        if (data.isEmpty() && isRefreshing) return this
        val current = ConcernModeSnapshot(
            data = data,
            hasMore = hasMore,
            nextPageTag = nextPageTag,
            forumCursor = forumCursor,
            loaded = true,
        )
        return withSnapshot(mode, current)
    }
}

sealed interface ConcernUiEvent : UiEvent
