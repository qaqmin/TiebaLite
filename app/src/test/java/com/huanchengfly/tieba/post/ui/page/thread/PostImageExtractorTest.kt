package com.huanchengfly.tieba.post.ui.page.thread

import com.huanchengfly.tieba.post.api.models.protos.PbContent
import org.junit.Assert.assertEquals
import org.junit.Test

class PostImageExtractorTest {
    @Test
    fun `extractImageUrls picks highest-res url per image and deduplicates`() {
        val contents = listOf(
            PbContent(type = 0, text = "纯文本"),
            PbContent(type = 3, originSrc = "https://img/orig1.jpg", bigCdnSrc = "https://img/big1.jpg"),
            PbContent(type = 3, originSrc = "", bigCdnSrc = "https://img/big2.jpg", cdnSrc = "https://img/cdn2.jpg"),
            PbContent(type = 3, originSrc = "https://img/orig1.jpg"),
            PbContent(type = 3, originSrc = "", bigCdnSrc = "", cdnSrc = "", src = "https://img/src3.jpg"),
        )
        assertEquals(
            listOf("https://img/orig1.jpg", "https://img/big2.jpg", "https://img/src3.jpg"),
            PostImageExtractor.extractImageUrls(contents),
        )
    }
}
