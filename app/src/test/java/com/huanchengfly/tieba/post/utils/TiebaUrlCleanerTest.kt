package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TiebaUrlCleanerTest {

    @Test
    fun `strips tracking params while preserving core thread params`() {
        val raw = "https://tieba.baidu.com/p/123456789?pid=987654&see_lz=1&share_from=tieba&share_uid=abc&fr=share&utm_source=app"
        assertEquals(
            "https://tieba.baidu.com/p/123456789?pid=987654&see_lz=1",
            TiebaUrlCleaner.cleanUrl(raw)
        )
    }

    @Test
    fun `removes query mark completely when only tracking params exist`() {
        val raw = "https://tieba.baidu.com/p/123456789?share_from=tieba&sfc=copy&tbclient=1"
        assertEquals(
            "https://tieba.baidu.com/p/123456789",
            TiebaUrlCleaner.cleanUrl(raw)
        )
    }

    @Test
    fun `preserves forum kw param and non-tieba urls untouched`() {
        val forumUrl = "https://tieba.baidu.com/f?kw=android&fr=index&share_source=1"
        assertEquals("https://tieba.baidu.com/f?kw=android", TiebaUrlCleaner.cleanUrl(forumUrl))

        val otherUrl = "https://github.com/qaqmin/TiebaLite?fr=test&utm_source=x"
        assertEquals(otherUrl, TiebaUrlCleaner.cleanUrl(otherUrl))
    }

    @Test
    fun `cleans tieba url embedded in share text`() {
        val share = "分享贴子 https://tieba.baidu.com/p/555666?pn=2&share_uid=xyz&fr=share 快来看"
        assertEquals(
            "分享贴子 https://tieba.baidu.com/p/555666?pn=2 快来看",
            TiebaUrlCleaner.cleanText(share)
        )
    }
}
