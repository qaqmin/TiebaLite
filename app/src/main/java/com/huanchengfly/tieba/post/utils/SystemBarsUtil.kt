package com.huanchengfly.tieba.post.utils

import android.graphics.Color
import android.os.Build
import android.view.Window
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

@Suppress("DEPRECATION")
fun Window.applyTransparentSystemBars(
    darkStatusIcons: Boolean,
    darkNavIcons: Boolean,
    enforceNavContrast: Boolean = false,
) {
    WindowCompat.setDecorFitsSystemWindows(this, false)
    statusBarColor = Color.TRANSPARENT
    navigationBarColor = Color.TRANSPARENT
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        isNavigationBarContrastEnforced = enforceNavContrast
    }
    WindowCompat.getInsetsController(this, decorView).apply {
        isAppearanceLightStatusBars = darkStatusIcons
        isAppearanceLightNavigationBars = darkNavIcons
    }
}

fun Window.setSystemBarsVisible(visible: Boolean) {
    val controller = WindowCompat.getInsetsController(this, decorView)
    if (visible) {
        controller.show(WindowInsetsCompat.Type.systemBars())
    } else {
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}
