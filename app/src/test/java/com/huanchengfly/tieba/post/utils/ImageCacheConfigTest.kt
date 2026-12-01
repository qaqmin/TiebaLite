package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageCacheConfigTest {
    @Test
    fun `sanitizeMaxSizeMb falls back to default and splits download and result cache 70-30`() {
        assertEquals(256, ImageCacheConfig.sanitizeMaxSizeMb(999))
        assertEquals(512, ImageCacheConfig.sanitizeMaxSizeMb(512))
        assertEquals("256 MB", ImageCacheConfig.formatLabel(256))
        assertEquals("1 GB", ImageCacheConfig.formatLabel(1024))

        val totalBytes = 100L * 1024L * 1024L
        assertEquals(totalBytes, ImageCacheConfig.downloadCacheBytes(100) + ImageCacheConfig.resultCacheBytes(100))
    }
}
