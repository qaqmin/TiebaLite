package com.huanchengfly.tieba.post.ui.utils

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.safeGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.huanchengfly.tieba.post.collectPreferenceAsState
import com.huanchengfly.tieba.post.dataStore

const val KEY_BOTTOM_BAR_INSETS_MODE = "bottom_bar_insets_mode"
const val KEY_BOTTOM_BAR_CUSTOM_HEIGHT = "bottom_bar_custom_height"

internal const val FALLBACK_GESTURE_HOTSPOT_DP = 28f
const val MIN_CUSTOM_BOTTOM_BAR_DP = 0f
const val MAX_CUSTOM_BOTTOM_BAR_DP = 48f
const val DEFAULT_CUSTOM_BOTTOM_BAR_DP = 16f

enum class BottomBarInsetsMode(val value: String) {
    /** 仅跟随系统导航栏高度（三键导航正常避让，隐藏手势条时紧贴底部不额外拉高） */
    FOLLOW_SYSTEM("follow_system"),

    /** 全面屏防误触抬高：取 navigationBars ∪ safeGestures，两者均为 0 时兜底 28dp */
    LIFT_UP("lift_up"),

    /** 用户自定义固定高度（0dp ~ 48dp） */
    CUSTOM("custom");

    companion object {
        fun fromValue(value: String?): BottomBarInsetsMode =
            entries.firstOrNull { it.value == value } ?: FOLLOW_SYSTEM
    }
}

internal fun resolveBottomBarInsetsDp(
    mode: BottomBarInsetsMode,
    navigationBarBottomDp: Float,
    safeGestureBottomDp: Float,
    customHeightDp: Float,
): Float {
    val navDp = navigationBarBottomDp.coerceAtLeast(0f)
    val gestureDp = safeGestureBottomDp.coerceAtLeast(0f)
    return when (mode) {
        BottomBarInsetsMode.FOLLOW_SYSTEM -> navDp
        BottomBarInsetsMode.LIFT_UP -> {
            val unionDp = maxOf(navDp, gestureDp)
            if (unionDp > 0f) unionDp else FALLBACK_GESTURE_HOTSPOT_DP
        }
        BottomBarInsetsMode.CUSTOM -> customHeightDp.coerceIn(
            MIN_CUSTOM_BOTTOM_BAR_DP,
            MAX_CUSTOM_BOTTOM_BAR_DP,
        )
    }
}

/**
 * 根据用户在「设置 → 个性化 → 底栏底部留白」中的配置计算底栏底部安全区高度。
 */
@Composable
fun bottomBarInsetsHeight(): Dp {
    val dataStore = LocalContext.current.dataStore
    val modeValue by dataStore.collectPreferenceAsState(
        key = stringPreferencesKey(KEY_BOTTOM_BAR_INSETS_MODE),
        defaultValue = BottomBarInsetsMode.FOLLOW_SYSTEM.value,
    )
    val customHeightDp by dataStore.collectPreferenceAsState(
        key = floatPreferencesKey(KEY_BOTTOM_BAR_CUSTOM_HEIGHT),
        defaultValue = DEFAULT_CUSTOM_BOTTOM_BAR_DP,
    )
    val density = LocalDensity.current
    val navBottomDp = with(density) { WindowInsets.navigationBars.getBottom(density).toDp().value }
    val gestureBottomDp = with(density) { WindowInsets.safeGestures.getBottom(density).toDp().value }
    return resolveBottomBarInsetsDp(
        mode = BottomBarInsetsMode.fromValue(modeValue),
        navigationBarBottomDp = navBottomDp,
        safeGestureBottomDp = gestureBottomDp,
        customHeightDp = customHeightDp,
    ).dp
}

/**
 * 底栏手势热区避让：高度由 [bottomBarInsetsHeight] 决定；
 * 高度大于 0 时消费点击，避免触摸穿透到手势热区之下的内容。
 */
fun Modifier.bottomBarInsetsPadding(): Modifier = composed {
    val height = bottomBarInsetsHeight()
    if (height > 0.dp) {
        this
            .height(height)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    } else {
        this.height(0.dp)
    }
}

/**
 * 底栏手势热区占位 Spacer：高度逻辑同 [bottomBarInsetsPadding]。
 */
@Composable
fun BottomInsetsSpacer(modifier: Modifier = Modifier) {
    Spacer(modifier = modifier.bottomBarInsetsPadding())
}
