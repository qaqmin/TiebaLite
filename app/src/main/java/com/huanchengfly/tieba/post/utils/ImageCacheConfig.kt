package com.huanchengfly.tieba.post.utils

import android.content.Context

/**
 * Sketch 图片磁盘缓存上限配置（同步 SharedPreferences，供 Application.createSketch 启动期零阻塞读取）。
 */
object ImageCacheConfig {
    private const val PREF_NAME = "tiebalite_cache_config"
    private const val KEY_MAX_SIZE_MB = "image_cache_max_size_mb"

    const val DEFAULT_MAX_SIZE_MB = 256
    val OPTIONS_MB = listOf(100, 256, 512, 1024)

    fun getMaxSizeMb(context: Context): Int {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val saved = sp.getInt(KEY_MAX_SIZE_MB, DEFAULT_MAX_SIZE_MB)
        return sanitizeMaxSizeMb(saved)
    }

    fun setMaxSizeMb(context: Context, sizeMb: Int) {
        val sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        sp.edit().putInt(KEY_MAX_SIZE_MB, sanitizeMaxSizeMb(sizeMb)).apply()
    }

    fun sanitizeMaxSizeMb(sizeMb: Int): Int =
        if (sizeMb in OPTIONS_MB) sizeMb else DEFAULT_MAX_SIZE_MB

    fun formatLabel(sizeMb: Int): String =
        if (sizeMb >= 1024) "${sizeMb / 1024} GB" else "$sizeMb MB"

    /** 将总磁盘缓存预算按 70% 下载缓存 + 30% 解码结果缓存拆分 */
    fun downloadCacheBytes(totalMb: Int): Long =
        (sanitizeMaxSizeMb(totalMb) * 1024L * 1024L * 7L) / 10L

    fun resultCacheBytes(totalMb: Int): Long =
        (sanitizeMaxSizeMb(totalMb) * 1024L * 1024L * 3L) / 10L
}
