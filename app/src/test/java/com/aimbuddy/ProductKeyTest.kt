package com.aimbuddy

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks the on-phone key check against keys produced by the KERNØX key website
 * (`kernox-keys/api/generate.js`, same secret as [ProductKey]).
 */
class ProductKeyTest {

    private val validKeys = listOf(
        // Keys minted with the website generator and KERNX_KEY_SECRET.
        "KX-K1X4-G8DS-TY9N-SQ9N-78AG",
        "KX-0FCH-YCV8-V6BD-P8D3-WG50",
        "KX-3E2K-TKSR-41YR-FGD4-5W9G",
    )

    @Test
    fun acceptsWebsiteKeysInAnyCaseOrFormatting() {
        for (key in validKeys) {
            assertTrue(key, ProductKey.isValid(key))
            assertTrue(key, ProductKey.isValid(key.lowercase()))
            assertTrue(key, ProductKey.isValid("  " + key.replace("-", " ") + "  "))
            assertTrue(key, ProductKey.isValid(key.replace("-", "")))
            assertTrue(key, ProductKey.isValid(key.replace("0", "O").replace("1", "I")))
        }
    }

    @Test
    fun acceptsKeyWithFutureExpiry() {
        val key = validKeys.first()
        val exp = (System.currentTimeMillis() / 1000) + 86400
        assertTrue(key, ProductKey.isValid(key + "|exp=" + exp))
    }

    @Test
    fun rejectsExpiredKey() {
        val key = validKeys.first()
        val exp = (System.currentTimeMillis() / 1000) - 1
        assertFalse(key, ProductKey.isValid(key + "|exp=" + exp))
    }

    @Test
    fun rejectsMalformedExpirySuffix() {
        val key = validKeys.first()
        assertFalse(ProductKey.isValid(key + "|exp=abc"))
        assertFalse(ProductKey.isValid(key + "|wrong=123"))
        assertFalse(ProductKey.isValid(key + "|exp="))
    }

    @Test
    fun rejectsTamperedOrMalformedKeys() {
        val key = validKeys.first()
        // Flip one character in the body.
        val chars = key.replace("-", "").toCharArray()
        chars[chars.size - 1] = if (chars[chars.size - 1] == 'A') 'B' else 'A'
        val tampered = String(chars)
        assertFalse(tampered, ProductKey.isValid(tampered))
        assertFalse(ProductKey.isValid(""))
        assertFalse(ProductKey.isValid("KX-0000-0000-0000-0000-0000"))
        assertFalse(ProductKey.isValid("KX-XXXX-XXXX-XXXX-XXXX-XXXX"))
        assertFalse(ProductKey.isValid("not a key"))
        assertFalse(ProductKey.isValid("AB-ABCD-ABCD-ABCD-ABCD-ABCD"))
        assertFalse(ProductKey.isValid(key + "A"))
    }
}
