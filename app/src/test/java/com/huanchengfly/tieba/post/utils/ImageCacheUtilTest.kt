package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageCacheUtilTest {

    @Test
    fun `formats bytes below 1KB`() {
        assertEquals("512.0B", ImageCacheUtil.getFormatSize(512.0))
        assertEquals("0.0B", ImageCacheUtil.getFormatSize(0.0))
    }

    @Test
    fun `formats kilobytes`() {
        assertEquals("1.00KB", ImageCacheUtil.getFormatSize(1024.0))
        assertEquals("1.50KB", ImageCacheUtil.getFormatSize(1536.0))
    }

    @Test
    fun `formats megabytes`() {
        assertEquals("1.00MB", ImageCacheUtil.getFormatSize(1024.0 * 1024.0))
        assertEquals("12.35MB", ImageCacheUtil.getFormatSize(12.345 * 1024.0 * 1024.0))
    }

    @Test
    fun `formats gigabytes`() {
        assertEquals("2.50GB", ImageCacheUtil.getFormatSize(2.5 * 1024.0 * 1024.0 * 1024.0))
    }
}
