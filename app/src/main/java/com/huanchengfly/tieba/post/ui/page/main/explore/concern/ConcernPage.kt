package com.huanchengfly.tieba.post.ui.page.main.explore.concern

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huanchengfly.tieba.post.api.models.protos.hasAgree
import com.huanchengfly.tieba.post.arch.CommonUiEvent.ScrollToTop.bindScrollToTopEvent
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.arch.wrapImmutable
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.pullRefreshIndicator
import com.huanchengfly.tieba.post.ui.page.LocalNavigator
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.FeedCard
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.LoadMoreLayout
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.BindScrollPauseImageLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun ConcernPage(
    viewModel: ConcernViewModel = pageViewModel()
) {
    val mode by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::mode,
        initial = ConcernMode.FORUMS
    )
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(ConcernUiIntent.Refresh(mode))
        viewModel.initialized = true
    }
    val navigator = LocalNavigator.current
    val isRefreshing by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::isRefreshing,
        initial = false
    )
    val isLoadingMore by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::isLoadingMore,
        initial = false
    )
    val hasMore by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::hasMore,
        initial = true
    )
    val nextPageTag by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::nextPageTag,
        initial = ""
    )
    val forumCursor by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::forumCursor,
        initial = 0
    )
    val forumRefreshRound by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::forumRefreshRound,
        initial = 0
    )
    val forumsSnapshot by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::forumsSnapshot,
        initial = ConcernModeSnapshot()
    )
    val usersSnapshot by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::usersSnapshot,
        initial = ConcernModeSnapshot()
    )
    val data by viewModel.uiState.collectPartialAsState(
        prop1 = ConcernUiState::data,
        initial = persistentListOf()
    )
    val pullRefreshState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = { viewModel.send(ConcernUiIntent.Refresh(mode, manualRefresh = true, refreshRound = forumRefreshRound)) })

    onGlobalEvent<GlobalEvent.Refresh>(
        filter = { it.key == "concern" }
    ) {
        viewModel.send(ConcernUiIntent.Refresh(mode, manualRefresh = true, refreshRound = forumRefreshRound))
    }

    val forumsListState = rememberLazyListState()
    val usersListState = rememberLazyListState()
    val lazyListState = if (mode == ConcernMode.FORUMS) forumsListState else usersListState
    BindScrollPauseImageLoad(lazyListState)
    viewModel.bindScrollToTopEvent(lazyListState = lazyListState)

    Box(
        modifier = Modifier.pullRefresh(pullRefreshState)
    ) {
        LoadMoreLayout(
            isLoading = isLoadingMore,
            onLoadMore = {
                if (hasMore) {
                    viewModel.send(ConcernUiIntent.LoadMore(nextPageTag, mode, forumCursor))
                }
            },
            lazyListState = lazyListState,
        ) {
            MyLazyColumn(
                state = lazyListState,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                item(key = "concern_mode_switcher") {
                    Container {
                        ConcernModeSwitcher(
                            currentMode = mode,
                            onSelect = { target ->
                                if (target != mode) {
                                    val cached = if (target == ConcernMode.FORUMS) forumsSnapshot.loaded else usersSnapshot.loaded
                                    viewModel.send(ConcernUiIntent.SwitchMode(target, hasCachedData = cached))
                                }
                            }
                        )
                    }
                }
                if (!isRefreshing && data.isEmpty()) {
                    item(key = "concern_empty_tip") {
                        Container {
                            Text(
                                text = if (mode == ConcernMode.FORUMS) {
                                    "还没有关注任何贴吧，去发现页逛逛并关注几个吧~"
                                } else {
                                    "暂无关注的人的动态，可切换到「关注的吧」浏览最新帖"
                                },
                                color = ExtendedTheme.colors.textSecondary,
                                style = MaterialTheme.typography.body2,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 48.dp)
                            )
                        }
                    }
                }
                itemsIndexed(
                    items = data,
                    key = { _, item -> "${item.recommendType}_${item.postData?.id}_${item.threadList?.id}" },
                    contentType = { _, item -> item.recommendType }
                ) { index, item ->
                    Container {
                        val thread = item.threadList
                        if (thread != null) {
                            Column {
                                FeedCard(
                                    item = wrapImmutable(thread),
                                    onClick = {
                                        navigator.navigate("thread/${it.threadId}")
                                    },
                                    onClickReply = {
                                        navigator.navigate("thread/${it.threadId}")
                                    },
                                    onAgree = {
                                        viewModel.send(
                                            ConcernUiIntent.Agree(
                                                it.threadId,
                                                it.firstPostId,
                                                it.hasAgree
                                            )
                                        )
                                    },
                                    onClickForum = { navigator.navigate("forum/${it.name}") },
                                    onClickUser = { navigator.navigate("user/${it.id}") },
                                )
                                if (index < data.size - 1) {
                                    VerticalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 2.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            backgroundColor = ExtendedTheme.colors.pullRefreshIndicator,
            contentColor = ExtendedTheme.colors.primary,
        )
    }
}

@Composable
private fun ConcernModeSwitcher(
    currentMode: ConcernMode,
    onSelect: (ConcernMode) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        ModeChip(
            label = "关注的吧",
            selected = currentMode == ConcernMode.FORUMS,
            onClick = { onSelect(ConcernMode.FORUMS) }
        )
        ModeChip(
            label = "关注的人",
            selected = currentMode == ConcernMode.USERS,
            onClick = { onSelect(ConcernMode.USERS) }
        )
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor = if (selected) ExtendedTheme.colors.primary else ExtendedTheme.colors.chip
    val textColor = if (selected) ExtendedTheme.colors.onAccent else ExtendedTheme.colors.textSecondary
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(100))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
