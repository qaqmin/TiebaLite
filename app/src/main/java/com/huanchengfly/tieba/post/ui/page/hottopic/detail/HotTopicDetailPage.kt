package com.huanchengfly.tieba.post.ui.page.hottopic.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.huanchengfly.tieba.post.R
import com.huanchengfly.tieba.post.arch.emitGlobalEvent
import com.huanchengfly.tieba.post.ui.common.theme.compose.ExtendedTheme
import com.huanchengfly.tieba.post.ui.common.theme.compose.Shapes
import com.huanchengfly.tieba.post.ui.page.ProvideNavigator
import com.huanchengfly.tieba.post.ui.page.search.thread.SearchThreadPage
import com.huanchengfly.tieba.post.ui.page.search.thread.SearchThreadSortType
import com.huanchengfly.tieba.post.ui.page.search.thread.SearchThreadUiEvent
import com.huanchengfly.tieba.post.ui.widgets.compose.BackNavigationIcon
import com.huanchengfly.tieba.post.ui.widgets.compose.LocalShouldLoad
import com.huanchengfly.tieba.post.ui.widgets.compose.MyScaffold
import com.huanchengfly.tieba.post.ui.widgets.compose.NetworkImage
import com.huanchengfly.tieba.post.ui.widgets.compose.TitleCentredToolbar
import com.huanchengfly.tieba.post.ui.widgets.compose.VerticalDivider
import com.huanchengfly.tieba.post.utils.StringUtil.getShortNumString
import kotlinx.coroutines.launch

@Composable
fun HotTopicDetailPage(
    topicName: String,
    topicDesc: String,
    discussNum: Long,
    topicImage: String,
    navigator: NavHostController,
) {
    val coroutineScope = rememberCoroutineScope()
    var sortType by remember { mutableIntStateOf(SearchThreadSortType.SORT_TYPE_RELATIVE) }

    MyScaffold(
        backgroundColor = Color.Transparent,
        topBar = {
            TitleCentredToolbar(
                title = "话题讨论",
                navigationIcon = {
                    BackNavigationIcon(onBackPressed = { navigator.popBackStack() })
                }
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExtendedTheme.colors.card)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "# $topicName #",
                            style = MaterialTheme.typography.subtitle1,
                            fontWeight = FontWeight.Bold,
                            color = ExtendedTheme.colors.text,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (topicDesc.isNotBlank()) {
                            Text(
                                text = topicDesc,
                                style = MaterialTheme.typography.body2,
                                color = ExtendedTheme.colors.textSecondary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (topicImage.isNotBlank()) {
                        NetworkImage(
                            imageUri = topicImage,
                            contentDescription = topicName,
                            modifier = Modifier
                                .size(60.dp)
                                .clip(Shapes.small),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (discussNum > 0L) {
                            stringResource(id = R.string.hot_num, discussNum.getShortNumString())
                        } else {
                            "相关讨论帖"
                        },
                        style = MaterialTheme.typography.caption,
                        color = ExtendedTheme.colors.primary,
                        fontWeight = FontWeight.Medium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SortPill(
                            label = "最热相关",
                            selected = sortType == SearchThreadSortType.SORT_TYPE_RELATIVE,
                            onClick = {
                                if (sortType != SearchThreadSortType.SORT_TYPE_RELATIVE) {
                                    sortType = SearchThreadSortType.SORT_TYPE_RELATIVE
                                    coroutineScope.launch {
                                        emitGlobalEvent(SearchThreadUiEvent.SwitchSortType(sortType))
                                    }
                                }
                            }
                        )
                        SortPill(
                            label = "最新发布",
                            selected = sortType == SearchThreadSortType.SORT_TYPE_NEWEST,
                            onClick = {
                                if (sortType != SearchThreadSortType.SORT_TYPE_NEWEST) {
                                    sortType = SearchThreadSortType.SORT_TYPE_NEWEST
                                    coroutineScope.launch {
                                        emitGlobalEvent(SearchThreadUiEvent.SwitchSortType(sortType))
                                    }
                                }
                            }
                        )
                    }
                }
            }
            VerticalDivider(thickness = 0.5.dp)

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                ProvideNavigator(navigator = navigator) {
                    CompositionLocalProvider(LocalShouldLoad provides true) {
                        SearchThreadPage(
                            keyword = topicName,
                            initialSortType = SearchThreadSortType.SORT_TYPE_RELATIVE,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SortPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (selected) ExtendedTheme.colors.primary else ExtendedTheme.colors.chip
    )
    val fg by animateColorAsState(
        targetValue = if (selected) ExtendedTheme.colors.onAccent else ExtendedTheme.colors.onChip
    )
    Text(
        text = label,
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(100))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
