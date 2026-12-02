package com.huanchengfly.tieba.post.ui.page.main.explore.hot

import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ContentAlpha
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.ui.page.Routes
import com.huanchengfly.tieba.post.arch.GlobalEvent
import com.huanchengfly.tieba.post.arch.collectPartialAsState
import com.huanchengfly.tieba.post.arch.onGlobalEvent
import com.huanchengfly.tieba.post.arch.pageViewModel
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.OrangeA700
import com.huanchengfly.tieba.post.ui.common.theme.compose.RedA700
import com.huanchengfly.tieba.post.ui.common.theme.compose.Shapes
import com.huanchengfly.tieba.post.ui.common.theme.compose.White
import com.huanchengfly.tieba.post.ui.common.theme.compose.Yellow
import com.huanchengfly.tieba.post.ui.common.theme.compose.pullRefreshIndicator
import com.huanchengfly.tieba.post.ui.widgets.compose.Container
import com.huanchengfly.tieba.post.ui.widgets.compose.LazyLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.MyLazyColumn
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun HotPage(
    navigator: NavHostController,
    viewModel: HotViewModel = pageViewModel()
) {
    LazyLoad(loaded = viewModel.initialized) {
        viewModel.send(HotUiIntent.Load)
        viewModel.initialized = true
    }
    onGlobalEvent<GlobalEvent.Refresh>(
        filter = { it.key == "hot" }
    ) {
        viewModel.send(HotUiIntent.Load)
    }

    val isLoading by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::isRefreshing,
        initial = false
    )
    val rankedTopics by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::rankedTopics,
        initial = emptyList()
    )
    val selectedFilter by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::selectedFilter,
        initial = HotTopicFilter.ALL
    )
    val lastUpdatedAt by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::lastUpdatedAt,
        initial = 0L
    )
    val errorMessage by viewModel.uiState.collectPartialAsState(
        prop1 = HotUiState::errorMessage,
        initial = null
    )

    val displayedTopics = remember(rankedTopics, selectedFilter) {
        HotTopicRankHelper.filterTopics(rankedTopics, selectedFilter)
    }
    val hotCount = remember(rankedTopics) { rankedTopics.count { it.topic.topic_tag == 2 } }
    val newCount = remember(rankedTopics) { rankedTopics.count { it.topic.topic_tag == 1 } }

    val updatedLabel = remember(lastUpdatedAt, rankedTopics.size) {
        if (lastUpdatedAt > 0L) {
            val hhmm = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(lastUpdatedAt))
            "实时热议榜 · 更新于 $hhmm · 共 ${rankedTopics.size} 条"
        } else {
            "实时热议榜 · 下拉刷新获取最新榜单"
        }
    }

    val context = LocalContext.current
    val rankFontFamily = remember(context) {
        runCatching {
            FontFamily(Typeface.createFromAsset(context.assets, "bebas.ttf"))
        }.getOrDefault(FontFamily.SansSerif)
    }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isLoading,
        onRefresh = { viewModel.send(HotUiIntent.Load) }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pullRefresh(pullRefreshState)
    ) {
        MyLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            item(key = "HotRankHeader") {
                Container {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            ChipHeader(text = stringResource(id = R.string.hot_topic_rank))
                            Text(
                                text = updatedLabel,
                                color = ExtendedTheme.colors.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            HotFilterTab(
                                text = "${HotTopicFilter.ALL.label} (${rankedTopics.size})",
                                selected = selectedFilter == HotTopicFilter.ALL,
                                onSelected = { viewModel.send(HotUiIntent.SelectFilter(HotTopicFilter.ALL)) },
                                modifier = Modifier.weight(1f),
                            )
                            HotFilterTab(
                                text = "${HotTopicFilter.HOT.label} ($hotCount)",
                                selected = selectedFilter == HotTopicFilter.HOT,
                                onSelected = { viewModel.send(HotUiIntent.SelectFilter(HotTopicFilter.HOT)) },
                                modifier = Modifier.weight(1f),
                            )
                            HotFilterTab(
                                text = "${HotTopicFilter.NEW.label} ($newCount)",
                                selected = selectedFilter == HotTopicFilter.NEW,
                                onSelected = { viewModel.send(HotUiIntent.SelectFilter(HotTopicFilter.NEW)) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }

            if (errorMessage != null && rankedTopics.isEmpty()) {
                item(key = "HotRankError") {
                    Container {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = errorMessage ?: "加载失败",
                                color = ExtendedTheme.colors.textSecondary,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center,
                            )
                            TextButton(onClick = { viewModel.send(HotUiIntent.Load) }) {
                                Text("点击重试", color = ExtendedTheme.colors.primary)
                            }
                        }
                    }
                }
            } else if (!isLoading && displayedTopics.isEmpty()) {
                item(key = "HotRankEmpty") {
                    Container {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "当前筛选下暂无热议话题",
                                color = ExtendedTheme.colors.textSecondary,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = displayedTopics,
                    key = { "HotTopic_${it.rank}_${it.topic.topic_id}" },
                ) { entry ->
                    val onOpenTopic = {
                        navigator.navigate(Routes.hotTopicDetail(entry.topic.topic_name, entry.topic.topic_desc, entry.topic.discuss_num, entry.topic.topic_image))
                    }
                    Container {
                        if (selectedFilter == HotTopicFilter.ALL && entry.rank <= 3 && entry.topic.topic_image.isNotBlank()) {
                            FeaturedHotTopicCard(
                                entry = entry,
                                rankFontFamily = rankFontFamily,
                                onClick = onOpenTopic,
                            )
                        } else {
                            CompactHotTopicRow(
                                entry = entry,
                                rankFontFamily = rankFontFamily,
                                onClick = onOpenTopic,
                            )
                        }
                        VerticalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                        )
                    }
                }
            }
        }

        PullRefreshIndicator(
            refreshing = isLoading,
            state = pullRefreshState,
            modifier = Modifier.align(Alignment.TopCenter),
            backgroundColor = ExtendedTheme.colors.pullRefreshIndicator,
            contentColor = ExtendedTheme.colors.primary,
        )
    }
}

@Composable
private fun FeaturedHotTopicCard(
    entry: RankedHotTopic,
    rankFontFamily: FontFamily,
    onClick: () -> Unit,
) {
    val item = entry.topic
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.39f)
                .clip(Shapes.medium),
        ) {
            NetworkImage(
                imageUri = item.topic_image,
                contentDescription = item.topic_name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            RankBadge(
                rank = entry.rank,
                rankFontFamily = rankFontFamily,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = item.topic_name,
                style = MaterialTheme.typography.subtitle1,
                fontWeight = FontWeight.Bold,
                color = ExtendedTheme.colors.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            TopicTagBadge(tag = item.topic_tag)
        }
        if (item.topic_desc.isNotBlank()) {
            Text(
                text = item.topic_desc,
                style = MaterialTheme.typography.body2,
                color = ExtendedTheme.colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = stringResource(id = R.string.hot_num, item.discuss_num.getShortNumString()),
            style = MaterialTheme.typography.caption,
            color = rankColor(entry.rank),
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun CompactHotTopicRow(
    entry: RankedHotTopic,
    rankFontFamily: FontFamily,
    onClick: () -> Unit,
) {
    val item = entry.topic
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "${entry.rank}",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = rankFontFamily,
            color = rankColor(entry.rank),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .width(26.dp)
                .padding(top = 1.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.topic_name,
                    style = MaterialTheme.typography.subtitle1,
                    fontWeight = FontWeight.SemiBold,
                    color = ExtendedTheme.colors.text,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                TopicTagBadge(tag = item.topic_tag)
            }
            if (item.topic_desc.isNotBlank()) {
                Text(
                    text = item.topic_desc,
                    style = MaterialTheme.typography.body2,
                    color = ExtendedTheme.colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(id = R.string.hot_num, item.discuss_num.getShortNumString()),
                style = MaterialTheme.typography.caption,
                color = ExtendedTheme.colors.textSecondary,
            )
        }
        if (item.topic_image.isNotBlank()) {
            NetworkImage(
                imageUri = item.topic_image,
                contentDescription = item.topic_name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(Shapes.small),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun RankBadge(
    rank: Int,
    rankFontFamily: FontFamily,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "TOP $rank",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = White,
        fontFamily = rankFontFamily,
        modifier = modifier
            .background(
                color = rankColor(rank),
                shape = RoundedCornerShape(bottomEnd = 8.dp),
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

@Composable
private fun TopicTagBadge(tag: Int) {
    when (tag) {
        2 -> Text(
            text = stringResource(id = R.string.topic_tag_hot),
            fontSize = 10.sp,
            color = White,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(RedA700)
                .padding(vertical = 2.dp, horizontal = 4.dp),
        )
        1 -> Text(
            text = stringResource(id = R.string.topic_tag_new),
            fontSize = 10.sp,
            color = White,
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(OrangeA700)
                .padding(vertical = 2.dp, horizontal = 4.dp),
        )
    }
}

@Composable
private fun rankColor(rank: Int) = when (rank) {
    1 -> RedA700
    2 -> OrangeA700
    3 -> Yellow
    else -> MaterialTheme.colors.onBackground.copy(ContentAlpha.medium)
}

@Composable
private fun HotFilterTab(
    text: String,
    selected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor by animateColorAsState(
        targetValue = if (selected) ExtendedTheme.colors.onAccent else ExtendedTheme.colors.onChip
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) ExtendedTheme.colors.primary else ExtendedTheme.colors.chip
    )
    Text(
        text = text,
        textAlign = TextAlign.Center,
        color = textColor,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(100))
            .background(backgroundColor)
            .clickable(onClick = onSelected)
            .padding(vertical = 5.dp, horizontal = 8.dp),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun ChipHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        color = ExtendedTheme.colors.onChip,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(100))
            .then(modifier)
            .background(color = ExtendedTheme.colors.chip)
            .padding(horizontal = 14.dp, vertical = 4.dp),
    )
}
