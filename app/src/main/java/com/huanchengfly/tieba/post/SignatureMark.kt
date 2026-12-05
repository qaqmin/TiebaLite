// TiebaLite - Copyright (C) 2026 qaqmin <https://github.com/qaqmin/TiebaLite>
package com.huanchengfly.tieba.post

import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Internal provenance verification module (anti-tamper / authorship watermark).
 * Maintainer: qaqmin
 * Official Repository: https://github.com/qaqmin/TiebaLite
 * Codeberg Mirror: https://codeberg.org/min09577/TiebaLite
 */
object SignatureMark {
    const val AUTHOR = "qaqmin"
    const val REPO_URL = "https://github.com/qaqmin/TiebaLite"
    const val MIRROR_URL = "https://codeberg.org/min09577/TiebaLite"

    private val K1 = byteArrayOf(0x71.toByte(), 0x61.toByte(), 0x71.toByte(), 0x6D.toByte(), 0x69.toByte(), 0x6E.toByte(), 0x21.toByte(), 0x23.toByte())
    private val K2 = byteArrayOf(0x54.toByte(), 0x69.toByte(), 0x65.toByte(), 0x62.toByte(), 0x61.toByte(), 0x4C.toByte(), 0x32.toByte(), 0x36.toByte())
    private val S1 = byteArrayOf(0x20.toByte(), 0x36.toByte(), 0x2C.toByte(), 0xAC.toByte(), 0x35.toByte(), 0xB5.toByte(), 0xA0.toByte(), 0x4D.toByte(), 0x59.toByte(), 0x86.toByte(), 0x75.toByte(), 0xE7.toByte(), 0x2D.toByte(), 0x62.toByte(), 0x3E.toByte(), 0xBF.toByte())
    private val S2 = byteArrayOf(0xE3.toByte(), 0xB0.toByte(), 0x73.toByte(), 0x29.toByte(), 0x08.toByte(), 0xE1.toByte(), 0x6B.toByte(), 0x6C.toByte(), 0x5D.toByte(), 0x9F.toByte(), 0xD5.toByte(), 0x1C.toByte(), 0x42.toByte(), 0xA6.toByte(), 0x8C.toByte(), 0x2A.toByte(), 0xF9.toByte(), 0x93.toByte(), 0x44.toByte(), 0x60.toByte(), 0x01.toByte(), 0x68.toByte(), 0xEB.toByte(), 0x41.toByte(), 0xAC.toByte(), 0xEB.toByte())

    private fun key(): SecretKeySpec {
        val full = ByteArray(16)
        K1.copyInto(full, 0)
        K2.copyInto(full, 8)
        return SecretKeySpec(full, "AES")
    }

    private fun dec(data: ByteArray, ivSeed: Byte): String = try {
        val cipher = Cipher.getInstance("AES/CTR/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), IvParameterSpec(ByteArray(16) { ivSeed }))
        String(cipher.doFinal(data), Charsets.UTF_8).trim('\u0000')
    } catch (_: Exception) { "" }

    fun mark(): String = dec(S1, 0x11) + dec(S2, 0x22)

    fun verify(): Boolean = mark() == "$AUTHOR|$REPO_URL"
}
