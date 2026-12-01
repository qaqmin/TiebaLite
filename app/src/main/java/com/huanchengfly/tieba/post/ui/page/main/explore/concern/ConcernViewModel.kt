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
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import javax.inject.Inject

enum class ConcernMode {
    FORUMS,
    USERS,
}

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
            else -> null
        }

    private object ExplorePartialChangeProducer : PartialChangeProducer<ConcernUiIntent, ConcernPartialChange, ConcernUiState> {
        private const val MAX_CONCURRENT_FORUM_REQUESTS = 3

        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<ConcernUiIntent>): Flow<ConcernPartialChange> =
            merge(
                intentFlow.filterIsInstance<ConcernUiIntent.SwitchMode>().flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ConcernUiIntent.Refresh>().flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ConcernUiIntent.LoadMore>().flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<ConcernUiIntent.Agree>().flatMapConcat { it.producePartialChange() },
            )

        private fun ConcernUiIntent.SwitchMode.producePartialChange(): Flow<ConcernPartialChange> =
            when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(cursor = 0, isRefresh = true, modeOverride = mode)
                ConcernMode.USERS -> fetchUserLikeRefresh(modeOverride = mode)
            }

        private fun ConcernUiIntent.Refresh.producePartialChange(): Flow<ConcernPartialChange> =
            when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(cursor = 0, isRefresh = true, modeOverride = null)
                ConcernMode.USERS -> fetchUserLikeRefresh(modeOverride = null)
            }

        private fun ConcernUiIntent.LoadMore.producePartialChange(): Flow<ConcernPartialChange> =
            when (mode) {
                ConcernMode.FORUMS -> fetchFollowedForumsBatch(cursor = forumCursor, isRefresh = false, modeOverride = null)
                ConcernMode.USERS -> fetchUserLikeLoadMore(pageTag)
            }

        private fun fetchFollowedForumsBatch(
            cursor: Int,
            isRefresh: Boolean,
            modeOverride: ConcernMode?,
        ): Flow<ConcernPartialChange> = flow {
            if (modeOverride != null) {
                emit(ConcernPartialChange.SwitchMode(modeOverride))
            }
            emit(if (isRefresh) ConcernPartialChange.Refresh.Start else ConcernPartialChange.LoadMore.Start)

            val forums = FollowedForumsRepository.ensureLoadedForums(forceRefresh = isRefresh && cursor == 0)
            val plan = ConcernFeedAggregator.planBatch(forums, cursor)
            if (plan.forums.isEmpty()) {
                if (isRefresh) {
                    emit(
                        ConcernPartialChange.Refresh.Success(
                            data = emptyList(),
                            hasMore = false,
                            nextPageTag = "",
                            nextForumCursor = plan.nextCursor,
                        )
                    )
                } else {
                    emit(
                        ConcernPartialChange.LoadMore.Success(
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
                        data = merged,
                        hasMore = plan.hasMore,
                        nextPageTag = "",
                        nextForumCursor = plan.nextCursor,
                    )
                )
            } else {
                emit(
                    ConcernPartialChange.LoadMore.Success(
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

        private fun fetchUserLikeRefresh(modeOverride: ConcernMode?): Flow<ConcernPartialChange> =
            TiebaApi.getInstance().userLikeFlow("", App.INSTANCE.appPreferences.userLikeLastRequestUnix, 1)
                .map<UserLikeResponse, ConcernPartialChange> {
                    App.INSTANCE.appPreferences.userLikeLastRequestUnix = it.data_?.requestUnix ?: 0L
                    ConcernPartialChange.Refresh.Success(
                        data = it.toData(),
                        hasMore = it.data_?.hasMore == 1,
                        nextPageTag = it.data_?.pageTag ?: "",
                        nextForumCursor = 0,
                    )
                }
                .onStart {
                    if (modeOverride != null) emit(ConcernPartialChange.SwitchMode(modeOverride))
                    emit(ConcernPartialChange.Refresh.Start)
                }
                .catch { emit(ConcernPartialChange.Refresh.Failure(it)) }

        private fun fetchUserLikeLoadMore(pageTag: String): Flow<ConcernPartialChange> =
            TiebaApi.getInstance().userLikeFlow(pageTag, App.INSTANCE.appPreferences.userLikeLastRequestUnix, 2)
                .map<UserLikeResponse, ConcernPartialChange> {
                    ConcernPartialChange.LoadMore.Success(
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
    data class SwitchMode(val mode: ConcernMode) : ConcernUiIntent

    data class Refresh(val mode: ConcernMode = ConcernMode.FORUMS) : ConcernUiIntent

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
    data class SwitchMode(val mode: ConcernMode) : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            oldState.copy(
                mode = mode,
                data = persistentListOf(),
                isRefreshing = true,
                isLoadingMore = false,
                hasMore = true,
                nextPageTag = "",
                forumCursor = 0,
            )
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
                is Success -> oldState.copy(
                    isRefreshing = false,
                    data = data.distinctById(),
                    hasMore = hasMore,
                    nextPageTag = nextPageTag,
                    forumCursor = nextForumCursor,
                )
                is Failure -> oldState.copy(isRefreshing = false)
            }

        data object Start : Refresh()

        data class Success(
            val data: List<ConcernData>,
            val hasMore: Boolean,
            val nextPageTag: String,
            val nextForumCursor: Int = 0,
        ) : Refresh()

        data class Failure(val error: Throwable) : Refresh()
    }

    sealed class LoadMore private constructor() : ConcernPartialChange {
        override fun reduce(oldState: ConcernUiState): ConcernUiState =
            when (this) {
                Start -> oldState.copy(isLoadingMore = true)
                is Success -> oldState.copy(
                    isLoadingMore = false,
                    data = (oldState.data + data).distinctById(),
                    hasMore = hasMore,
                    nextPageTag = nextPageTag,
                    forumCursor = nextForumCursor,
                )
                is Failure -> oldState.copy(isLoadingMore = false)
            }

        data object Start : LoadMore()

        data class Success(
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
    val data: ImmutableList<ConcernData> = persistentListOf(),
) : UiState

sealed interface ConcernUiEvent : UiEvent
