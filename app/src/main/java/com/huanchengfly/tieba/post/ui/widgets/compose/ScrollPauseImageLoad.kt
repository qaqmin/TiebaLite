package com.huanchengfly.tieba.post.ui.widgets.compose

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import com.github.panpf.sketch.request.PauseLoadWhenScrollingDrawableDecodeInterceptor
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 将 LazyListState 的滑动状态以零重组方式（snapshotFlow）绑定到 Sketch 的
 * PauseLoadWhenScrollingDrawableDecodeInterceptor，避免快速滑帖时高频解码引发掉帧与内存抖动；
 * 页面退出时通过 DisposableEffect 自动复位，防止离开页面后图片停止加载。
 */
@Composable
fun BindScrollPauseImageLoad(lazyListState: LazyListState) {
    LaunchedEffect(lazyListState) {
        snapshotFlow { lazyListState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { scrolling ->
                PauseLoadWhenScrollingDrawableDecodeInterceptor.scrolling = scrolling
            }
    }
    DisposableEffect(lazyListState) {
        onDispose {
            PauseLoadWhenScrollingDrawableDecodeInterceptor.scrolling = false
        }
    }
}
