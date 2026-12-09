package com.huanchengfly.tieba.post.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class BottomBarInsetsTest {

    @Test
    fun followSystem_returnsZeroWhenGestureBarHidden() {
        val result = resolveBottomBarInsetsDp(
            mode = BottomBarInsetsMode.FOLLOW_SYSTEM,
            navigationBarBottomDp = 0f,
            safeGestureBottomDp = 28f,
            customHeightDp = 16f,
        )
        assertEquals(0f, result, 0.001f)
    }

    @Test
    fun followSystem_preservesThreeButtonNavBarHeight() {
        val result = resolveBottomBarInsetsDp(
            mode = BottomBarInsetsMode.FOLLOW_SYSTEM,
            navigationBarBottomDp = 48f,
            safeGestureBottomDp = 0f,
            customHeightDp = 16f,
        )
        assertEquals(48f, result, 0.001f)
    }

    @Test
    fun liftUp_fallsBackTo28dpWhenBothInsetsZero() {
        val result = resolveBottomBarInsetsDp(
            mode = BottomBarInsetsMode.LIFT_UP,
            navigationBarBottomDp = 0f,
            safeGestureBottomDp = 0f,
            customHeightDp = 16f,
        )
        assertEquals(FALLBACK_GESTURE_HOTSPOT_DP, result, 0.001f)
    }

    @Test
    fun liftUp_usesMaxOfNavigationBarAndSafeGestures() {
        val result = resolveBottomBarInsetsDp(
            mode = BottomBarInsetsMode.LIFT_UP,
            navigationBarBottomDp = 16f,
            safeGestureBottomDp = 32f,
            customHeightDp = 0f,
        )
        assertEquals(32f, result, 0.001f)
    }

    @Test
    fun custom_clampsWithinAllowedRange() {
        assertEquals(
            0f,
            resolveBottomBarInsetsDp(BottomBarInsetsMode.CUSTOM, 24f, 28f, -10f),
            0.001f,
        )
        assertEquals(
            12f,
            resolveBottomBarInsetsDp(BottomBarInsetsMode.CUSTOM, 24f, 28f, 12f),
            0.001f,
        )
        assertEquals(
            48f,
            resolveBottomBarInsetsDp(BottomBarInsetsMode.CUSTOM, 24f, 28f, 80f),
            0.001f,
        )
    }

    @Test
    fun fromValue_defaultsToFollowSystemOnNullOrUnknown() {
        assertEquals(BottomBarInsetsMode.FOLLOW_SYSTEM, BottomBarInsetsMode.fromValue(null))
        assertEquals(BottomBarInsetsMode.FOLLOW_SYSTEM, BottomBarInsetsMode.fromValue("invalid"))
        assertEquals(BottomBarInsetsMode.LIFT_UP, BottomBarInsetsMode.fromValue("lift_up"))
        assertEquals(BottomBarInsetsMode.CUSTOM, BottomBarInsetsMode.fromValue("custom"))
    }
}
