package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import androidx.compose.runtime.Stable
import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.protos.topicList.NewTopicList
import com.huanchengfly.tieba.post.api.models.protos.topicList.TopicListResponse
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject

enum class HotTopicFilter(val label: String) {
    ALL("全部"),
    HOT("热门"),
    NEW("新上榜"),
}

data class RankedHotTopic(
    val rank: Int,
    val topic: NewTopicList,
)

internal object HotTopicRankHelper {
    fun buildRankedList(rawTopics: List<NewTopicList>): List<RankedHotTopic> {
        val seenIds = HashSet<Long>(rawTopics.size)
        val result = ArrayList<RankedHotTopic>(rawTopics.size)
        for (item in rawTopics) {
            if (item.topic_name.isBlank()) continue
            if (item.topic_id != 0L && !seenIds.add(item.topic_id)) continue
            result.add(RankedHotTopic(rank = result.size + 1, topic = item))
        }
        return result
    }

    fun filterTopics(
        rankedTopics: List<RankedHotTopic>,
        filter: HotTopicFilter,
    ): List<RankedHotTopic> = when (filter) {
        HotTopicFilter.ALL -> rankedTopics
        HotTopicFilter.HOT -> rankedTopics.filter { it.topic.topic_tag == 2 }
        HotTopicFilter.NEW -> rankedTopics.filter { it.topic.topic_tag == 1 }
    }
}

@Stable
@HiltViewModel
class HotViewModel @Inject constructor() :
    BaseViewModel<HotUiIntent, HotPartialChange, HotUiState, HotUiEvent>() {
    override fun createInitialState(): HotUiState = HotUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<HotUiIntent, HotPartialChange, HotUiState> =
        HotPartialChangeProducer

    private object HotPartialChangeProducer :
        PartialChangeProducer<HotUiIntent, HotPartialChange, HotUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<HotUiIntent>): Flow<HotPartialChange> =
            merge(
                intentFlow.filterIsInstance<HotUiIntent.Load>()
                    .flatMapLatest { produceLoadPartialChange() },
                intentFlow.filterIsInstance<HotUiIntent.SelectFilter>()
                    .flatMapLatest { flowOf(HotPartialChange.SelectFilter(it.filter)) },
            )

        private fun produceLoadPartialChange(): Flow<HotPartialChange.Load> =
            TiebaApi.getInstance().topicListFlow()
                .map<TopicListResponse, HotPartialChange.Load> { response ->
                    val raw = response.data_?.topic_list.orEmpty()
                    val ranked = HotTopicRankHelper.buildRankedList(raw)
                    HotPartialChange.Load.Success(
                        topics = ranked,
                        updatedAt = System.currentTimeMillis(),
                    )
                }
                .onStart { emit(HotPartialChange.Load.Start) }
                .catch { emit(HotPartialChange.Load.Failure(it)) }
    }
}

sealed interface HotUiIntent : UiIntent {
    object Load : HotUiIntent

    data class SelectFilter(val filter: HotTopicFilter) : HotUiIntent
}

sealed interface HotPartialChange : PartialChange<HotUiState> {
    sealed class Load : HotPartialChange {
        override fun reduce(oldState: HotUiState): HotUiState =
            when (this) {
                Start -> oldState.copy(isRefreshing = true, errorMessage = null)
                is Success -> oldState.copy(
                    isRefreshing = false,
                    errorMessage = null,
                    rankedTopics = topics.toImmutableList(),
                    lastUpdatedAt = updatedAt,
                )
                is Failure -> oldState.copy(
                    isRefreshing = false,
                    errorMessage = error.message ?: "加载热榜失败，请下拉重试",
                )
            }

        object Start : Load()

        data class Success(
            val topics: List<RankedHotTopic>,
            val updatedAt: Long,
        ) : Load()

        data class Failure(
            val error: Throwable,
        ) : Load()
    }

    data class SelectFilter(val filter: HotTopicFilter) : HotPartialChange {
        override fun reduce(oldState: HotUiState): HotUiState =
            oldState.copy(selectedFilter = filter)
    }
}

data class HotUiState(
    val isRefreshing: Boolean = true,
    val selectedFilter: HotTopicFilter = HotTopicFilter.ALL,
    val rankedTopics: ImmutableList<RankedHotTopic> = persistentListOf(),
    val lastUpdatedAt: Long = 0L,
    val errorMessage: String? = null,
) : UiState

sealed interface HotUiEvent : UiEvent
