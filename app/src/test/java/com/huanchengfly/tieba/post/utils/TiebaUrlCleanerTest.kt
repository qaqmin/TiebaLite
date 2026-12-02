package com.huanchengfly.tieba.post.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TiebaUrlCleanerTest {

    @Test
    fun `cleanUrl strips tracking params while preserving core thread and forum params`() {
        val raw = "https://tieba.baidu.com/p/987654321?pid=111&share_from=app&fr=share&utm_source=wx&see_lz=1"
        assertEquals(
            "https://tieba.baidu.com/p/987654321?pid=111&see_lz=1",
            TiebaUrlCleaner.cleanUrl(raw),
        )
    }

    @Test
    fun `cleanText trims trailing Chinese punctuation and cleans jump2 and wapp hosts`() {
        val text = "快来看这个贴子 https://jump2.bdimg.com/p/12345678?share_source=1&fr=ios，太强了"
        assertEquals(
            "快来看这个贴子 https://jump2.bdimg.com/p/12345678，太强了",
            TiebaUrlCleaner.cleanText(text),
        )
    }

    @Test
    fun `parseTiebaLink parses forum kw, wapp kz, jump2 thread, and ignores non-tieba links`() {
        val forumLink = TiebaUrlCleaner.parseTiebaLink("分享贴吧 https://tieba.baidu.com/f?kw=android&share_from=app。")
        assertTrue(forumLink is ParsedTiebaLink.Forum)
        assertEquals("android", (forumLink as ParsedTiebaLink.Forum).forumName)

        val wappThread = TiebaUrlCleaner.parseTiebaLink("https://wapp.baidu.com/mo/q/m?kz=888777&fr=share")
        assertTrue(wappThread is ParsedTiebaLink.Thread)
        assertEquals("888777", (wappThread as ParsedTiebaLink.Thread).threadId)

        val jump2Thread = TiebaUrlCleaner.parseTiebaLink("【贴吧】https://jump2.bdimg.com/p/555666?share_uid=99】")
        assertTrue(jump2Thread is ParsedTiebaLink.Thread)
        assertEquals("555666", (jump2Thread as ParsedTiebaLink.Thread).threadId)

        assertNull(TiebaUrlCleaner.parseTiebaLink("https://example.com/p/123"))
    }
}
