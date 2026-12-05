// TiebaLite - Copyright (C) 2026 qaqmin <https://github.com/qaqmin/TiebaLite>
package com.huanchengfly.tieba.post

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SignatureMarkTest {
    @Test
    fun testProvenanceMarkVerifies() {
        assertEquals("qaqmin", SignatureMark.AUTHOR)
        assertEquals("https://github.com/qaqmin/TiebaLite", SignatureMark.REPO_URL)
        assertEquals("https://codeberg.org/min09577/TiebaLite", SignatureMark.MIRROR_URL)
        assertEquals("qaqmin|https://github.com/qaqmin/TiebaLite", SignatureMark.mark())
        assertTrue(SignatureMark.verify())
    }
}
