package com.huanchengfly.tieba.post.ui.page.photoview

import com.huanchengfly.tieba.post.api.TiebaApi
import com.huanchengfly.tieba.post.api.models.PicPageBean
import com.huanchengfly.tieba.post.arch.BaseViewModel
import com.huanchengfly.tieba.post.arch.PartialChange
import com.huanchengfly.tieba.post.arch.PartialChangeProducer
import com.huanchengfly.tieba.post.arch.UiEvent
import com.huanchengfly.tieba.post.arch.UiIntent
import com.huanchengfly.tieba.post.arch.UiState
import com.huanchengfly.tieba.post.models.LoadPicPageData
import com.huanchengfly.tieba.post.models.PhotoViewData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onStart


private val HTTPS_UPGRADE_HOSTS = setOf(
    "tiebapic.baidu.com",
    "imgsrc.baidu.com",
    "imgsa.baidu.com",
    "hiphotos.baidu.com",
    "gsp0.baidu.com",
    "gsp1.baidu.com",
    "gss0.baidu.com",
    "gss3.baidu.com",
    "imgsrc.bdimg.com",
)

internal fun upgradeTiebaImageUrl(rawUrl: String?): String {
    val trimmed = rawUrl?.trim().orEmpty()
    if (!trimmed.startsWith("http://", ignoreCase = true)) return trimmed
    val rest = trimmed.substring(7)
    val hostEnd = rest.indexOfAny(charArrayOf('/', ':', '?', '#'))
    val host = (if (hostEnd == -1) rest else rest.substring(0, hostEnd)).lowercase()
    val shouldUpgrade = host in HTTPS_UPGRADE_HOSTS ||
        host.endsWith(".bdstatic.com") ||
        host.endsWith(".bcebos.com") ||
        host.endsWith(".baidustatic.com")
    return if (shouldUpgrade) "https://$rest" else trimmed
}

class PhotoViewViewModel :
    BaseViewModel<PhotoViewUiIntent, PhotoViewPartialChange, PhotoViewUiState, PhotoViewUiEvent>() {
    override fun createInitialState(): PhotoViewUiState  = PhotoViewUiState()

    override fun createPartialChangeProducer(): PartialChangeProducer<PhotoViewUiIntent, PhotoViewPartialChange, PhotoViewUiState> = PhotoViewPartialChangeProducer

    private object PhotoViewPartialChangeProducer : PartialChangeProducer<PhotoViewUiIntent, PhotoViewPartialChange, PhotoViewUiState> {
        @OptIn(ExperimentalCoroutinesApi::class)
        override fun toPartialChangeFlow(intentFlow: Flow<PhotoViewUiIntent>): Flow<PhotoViewPartialChange> =
            merge(
                intentFlow.filterIsInstance<PhotoViewUiIntent.Init>()
                    .flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<PhotoViewUiIntent.LoadPrev>()
                    .flatMapConcat { it.producePartialChange() },
                intentFlow.filterIsInstance<PhotoViewUiIntent.LoadMore>()
                    .flatMapConcat { it.producePartialChange() },
            )

        private fun List<PicPageBean.PicBean>.toPhotoViewItems(): List<PhotoViewItem> =
            map {
                val originUrl = listOf(
                    it.img.original.originalSrc,
                    it.img.original.bigCdnSrc,
                    it.img.original.url,
                    it.img.original.waterUrl,
                    it.img.medium?.url,
                    it.img.screen?.url,
                ).firstOrNull { u -> !u.isNullOrBlank() }
                    .let(::upgradeTiebaImageUrl)
                val fallbackUrl = listOf(
                    it.img.original.bigCdnSrc,
                    it.img.original.url,
                    it.img.original.waterUrl,
                    it.img.medium?.url,
                    it.img.screen?.url,
                ).map(::upgradeTiebaImageUrl)
                    .firstOrNull { u -> u.isNotBlank() && u != originUrl }
                PhotoViewItem(
                    picId = it.img.original.id,
                    originUrl = originUrl,
                    url = fallbackUrl,
                    overallIndex = it.overAllIndex.toInt(),
                    postId = it.postId?.toLongOrNull()
                )
            }

        private fun PhotoViewUiIntent.LoadPrev.producePartialChange(): Flow<PhotoViewPartialChange.LoadPrev> =
            TiebaApi.getInstance()
                .picPageFlow(
                    forumId = data.forumId.toString(),
                    forumName = data.forumName,
                    threadId = data.threadId.toString(),
                    seeLz = data.seeLz,
                    picId = picId,
                    picIndex = overallIndex.toString(),
                    objType = data.objType,
                    prev = true
                )
                .map<PicPageBean, PhotoViewPartialChange.LoadPrev> { picPageBean ->
                    val items = picPageBean.picList.toPhotoViewItems()
                    val hasPrev = items.first().overallIndex > 1
                    PhotoViewPartialChange.LoadPrev.Success(
                        hasPrev = hasPrev,
                        currentPicId = picId,
                        items = items
                    )
                }
                .onStart { emit(PhotoViewPartialChange.LoadPrev.Start) }
                .catch {
                    emit(PhotoViewPartialChange.LoadPrev.Failure(it))
                }

        private fun PhotoViewUiIntent.LoadMore.producePartialChange(): Flow<PhotoViewPartialChange.LoadMore> =
            TiebaApi.getInstance()
                .picPageFlow(
                    forumId = data.forumId.toString(),
                    forumName = data.forumName,
                    threadId = data.threadId.toString(),
                    seeLz = data.seeLz,
                    picId = picId,
                    picIndex = overallIndex.toString(),
                    objType = data.objType,
                    prev = false
                )
                .map<PicPageBean, PhotoViewPartialChange.LoadMore> { picPageBean ->
                    val items = picPageBean.picList.toPhotoViewItems()
                    val hasNext = items.last().overallIndex < picPageBean.picAmount.toInt()
                    PhotoViewPartialChange.LoadMore.Success(
                        hasNext = hasNext,
                        items = items
                    )
                }
                .onStart { emit(PhotoViewPartialChange.LoadMore.Start) }
                .catch {
                    emit(PhotoViewPartialChange.LoadMore.Failure(it))
                }

        private fun PhotoViewUiIntent.Init.producePartialChange(): Flow<PhotoViewPartialChange.Init> {
            val localFallbackItems = data.picItems.mapIndexed { index, item ->
                val origin = upgradeTiebaImageUrl(item.originUrl.ifBlank { item.url })
                val fallback = upgradeTiebaImageUrl(item.url).takeIf { it.isNotBlank() && it != origin }
                PhotoViewItem(
                    picId = item.picId,
                    originUrl = origin,
                    url = fallback,
                    overallIndex = index + 1,
                    postId = item.postId
                )
            }
            val localUrlByPicId = localFallbackItems.associateBy { it.picId }
            val flow = if (data.data == null) {
                flowOf(
                    PhotoViewPartialChange.Init.Success(
                        items = localFallbackItems,
                        hasNext = false,
                        hasPrev = false,
                        totalAmount = localFallbackItems.size,
                        initialIndex = data.index.coerceIn(0, (localFallbackItems.size - 1).coerceAtLeast(0)),
                        loadPicPageData = null
                    )
                )
            } else {
                TiebaApi.getInstance()
                    .picPageFlow(
                        forumId = data.data.forumId.toString(),
                        forumName = data.data.forumName,
                        threadId = data.data.threadId.toString(),
                        seeLz = data.data.seeLz,
                        picId = data.data.picId,
                        picIndex = data.data.picIndex.toString(),
                        objType = data.data.objType,
                        prev = false
                    )
                    .map<PicPageBean, PhotoViewPartialChange.Init> { picPageBean ->
                        val picAmount = picPageBean.picAmount.toInt()
                        val fetchedItems = picPageBean.picList.toPhotoViewItems().map { fetched ->
                            val local = localUrlByPicId[fetched.picId]
                            val mergedFallback = fetched.url
                                ?: local?.url
                                ?: local?.originUrl?.takeIf { it.isNotBlank() && it != fetched.originUrl }
                            fetched.copy(url = mergedFallback)
                        }
                        val firstItemIndex = fetchedItems.first().overallIndex
                        val localItems =
                            if (data.data.picIndex <= 1) emptyList() else data.picItems.subList(
                                0,
                                (data.data.picIndex - 1).coerceAtMost(data.picItems.size)
                            ).mapIndexed { index, item ->
                                val origin = upgradeTiebaImageUrl(item.originUrl.ifBlank { item.url })
                                val fallback = upgradeTiebaImageUrl(item.url).takeIf { it.isNotBlank() && it != origin }
                                PhotoViewItem(
                                    picId = item.picId,
                                    originUrl = origin,
                                    url = fallback,
                                    overallIndex = firstItemIndex - (data.data.picIndex - 1 - index),
                                    postId = item.postId
                                )
                            }
                        val items = localItems + fetchedItems
                        val hasNext = items.last().overallIndex < picAmount
                        val hasPrev = items.first().overallIndex > 1
                        val initialIndex =
                            items.indexOfFirst { it.picId == data.data.picId }.takeIf { it != -1 }
                                ?: (data.data.picIndex - 1).coerceIn(0, (items.size - 1).coerceAtLeast(0))
                        PhotoViewPartialChange.Init.Success(
                            hasPrev = hasPrev,
                            hasNext = hasNext,
                            totalAmount = picAmount,
                            items = items,
                            initialIndex = initialIndex,
                            loadPicPageData = data.data
                        )
                    }
                    .onStart {
                        if (localFallbackItems.isNotEmpty()) {
                            emit(
                                PhotoViewPartialChange.Init.Success(
                                    items = localFallbackItems,
                                    hasNext = false,
                                    hasPrev = false,
                                    totalAmount = localFallbackItems.size,
                                    initialIndex = data.index.coerceIn(0, localFallbackItems.size - 1),
                                    loadPicPageData = null
                                )
                            )
                        }
                    }
                    .catch {
                        emit(PhotoViewPartialChange.Init.Failure(data, it))
                    }
            }
            return flow
        }
    }
}

sealed interface PhotoViewUiIntent : UiIntent {
    data class Init(val data: PhotoViewData) : PhotoViewUiIntent

    data class LoadMore(
        val picId: String,
        val overallIndex: Int,
        val data: LoadPicPageData
    ) : PhotoViewUiIntent

    data class LoadPrev(
        val picId: String,
        val overallIndex: Int,
        val data: LoadPicPageData
    ) : PhotoViewUiIntent
}

sealed interface PhotoViewPartialChange : PartialChange<PhotoViewUiState> {
    sealed class Init : PhotoViewPartialChange {
        override fun reduce(oldState: PhotoViewUiState): PhotoViewUiState =
            when (this) {
                is Success -> oldState.copy(
                    data = items.toImmutableList(),
                    hasNext = hasNext,
                    hasPrev = hasPrev,
                    totalAmount = totalAmount,
                    initialIndex = initialIndex,
                    loadPicPageData = loadPicPageData,
                    isLoading = false
                )

                is Failure -> {
                    oldState.copy(
                        data = data.picItems.mapIndexed { index, item ->
                            val origin = upgradeTiebaImageUrl(item.originUrl.ifBlank { item.url })
                            val fallback = upgradeTiebaImageUrl(item.url).takeIf { it.isNotBlank() && it != origin }
                            PhotoViewItem(
                                picId = item.picId,
                                originUrl = origin,
                                url = fallback,
                                overallIndex = index + 1,
                                postId = item.postId
                            )
                        }.toImmutableList(),
                        hasNext = false,
                        hasPrev = false,
                        totalAmount = data.picItems.size,
                        initialIndex = data.index.coerceIn(0, (data.picItems.size - 1).coerceAtLeast(0)),
                        isLoading = false,
                    )
                }
            }

        data class Success(
            val items: List<PhotoViewItem>,
            val hasNext: Boolean,
            val hasPrev: Boolean,
            val totalAmount: Int,
            val initialIndex: Int,
            val loadPicPageData: LoadPicPageData?,
        ) : Init()

        data class Failure(
            val data: PhotoViewData,
            val error: Throwable
        ) : Init()
    }

    sealed class LoadPrev : PhotoViewPartialChange {
        override fun reduce(oldState: PhotoViewUiState): PhotoViewUiState =
            when (this) {
                Start -> oldState.copy(isLoading = true)

                is Success -> {
                    val items =
                        (items.filterNot { item -> oldState.data.any { item.picId == it.picId } } + oldState.data).toImmutableList()
                    val newIndex = items.indexOfFirst { it.picId == currentPicId }
                    oldState.copy(
                        data = items,
                        hasPrev = hasPrev,
                        isLoading = false,
                        initialIndex = newIndex
                    )
                }

                is Failure -> oldState.copy(isLoading = false)
            }

        data object Start : LoadPrev()

        data class Success(
            val items: List<PhotoViewItem>,
            val currentPicId: String,
            val hasPrev: Boolean,
        ) : LoadPrev()

        data class Failure(
            val error: Throwable
        ) : LoadPrev()
    }

    sealed class LoadMore : PhotoViewPartialChange {
        override fun reduce(oldState: PhotoViewUiState): PhotoViewUiState =
            when (this) {
                Start -> oldState.copy(isLoading = true)

                is Success -> oldState.copy(
                    data = (oldState.data + items.filterNot { item -> oldState.data.any { item.picId == it.picId } }).toImmutableList(),
                    hasNext = hasNext,
                    isLoading = false
                )

                is Failure -> oldState.copy(isLoading = false)
            }

        data object Start : LoadMore()

        data class Success(
            val items: List<PhotoViewItem>,
            val hasNext: Boolean,
        ) : LoadMore()

        data class Failure(
            val error: Throwable
        ) : LoadMore()
    }
}

data class PhotoViewUiState(
    val isLoading: Boolean = false,
    val data: ImmutableList<PhotoViewItem> = persistentListOf(),
    val totalAmount: Int = 0,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val initialIndex: Int = 0,
    val loadPicPageData: LoadPicPageData? = null,
) : UiState

sealed interface PhotoViewUiEvent : UiEvent

data class PhotoViewItem(
    val picId: String,
    val originUrl: String,
    val url: String?,
    val overallIndex: Int,
    val postId: Long? = null,
)