package com.aimbuddy

import android.content.Context
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * Product keys for KERNØX.
 *
 * A key looks like `KX-XXXX-XXXX-XXXX-XXXX-XXXX`. It carries a random 5-byte payload and a 7-byte
 * HMAC-SHA256 tag over that payload, written in Crockford base32 (no I, L, O or U). The matching
 * generator is the KERNØX key website; both sides share the same secret and the same `KX1` prefix.
 * A key may also carry an expiry, as `|exp=<unix-seconds>` after the key; an expired key is not
 * valid. The check runs on the phone, so an activated app works without a network connection.
 */
object ProductKey {

    private const val ALPHABET = "0123456789ABCDEFGHJKMNPQRSTVWXYZ"
    private const val PREFIX = "KX"
    private const val DATA_PREFIX = "KX1"
    private const val PAYLOAD_BYTES = 5
    private const val TAG_BYTES = 7
    private const val TOTAL_BYTES = PAYLOAD_BYTES + TAG_BYTES
    private const val BODY_CHARS = 20

    // Shared with the KERNØX key website (KERNX_KEY_SECRET on Vercel). Keep the two in step.
    private const val SECRET = "126e7693e9e0746847e6e35850e8fe1a931744bc0e53498090b03fb86befb0a1"

    private const val PREFS_NAME = "kernox_product_key"
    private const val PREF_KEY = "key"

    /** Upper-cases the key, drops separators and folds the look-alike letters into the alphabet. */
    fun normalize(input: String): String {
        val out = StringBuilder(input.length)
        for (raw in input.uppercase()) {
            val ch = when (raw) {
                'I', 'L' -> '1'
                'O' -> '0'
                else -> raw
            }
            if (ch in 'A'..'Z' || ch in '0'..'9') out.append(ch)
        }
        return out.toString()
    }

    /** Whether [input] is a key minted by the KERNØX key website. */
    fun isValid(input: String): Boolean {
        val (base, exp) = parseKey(input) ?: return false
        val code = normalize(base)
        if (code.length != PREFIX.length + BODY_CHARS || !code.startsWith(PREFIX)) return false
        val bytes = base32Decode(code.substring(PREFIX.length)) ?: return false
        val payload = bytes.copyOfRange(0, PAYLOAD_BYTES)
        val tag = bytes.copyOfRange(PAYLOAD_BYTES, TOTAL_BYTES)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(SECRET.toByteArray(Charsets.UTF_8), "HmacSHA256"))
        mac.update(DATA_PREFIX.toByteArray(Charsets.UTF_8))
        mac.update(payload)
        val expected = mac.doFinal().copyOfRange(0, TAG_BYTES)
        if (!MessageDigest.isEqual(tag, expected)) return false
        val expiresAt = exp
        if (expiresAt != null && expiresAt <= currentEpochSeconds()) return false
        return true
    }

    /** Splits an optional `|exp=<unix>` suffix off a key. */
    private fun parseKey(input: String): Pair<String, Long?>? {
        val bar = input.indexOf('|')
        if (bar < 0) return Pair(input, null)
        val base = input.substring(0, bar)
        val expPart = input.substring(bar + 1)
        val match = Regex("^\\s*exp=(\\d+)\\s*$").find(expPart) ?: return null
        return Pair(base, match.groupValues[1].toLong())
    }

    private fun currentEpochSeconds(): Long = System.currentTimeMillis() / 1000L

    /** The key stored on this phone, if one was activated. */
    fun savedKey(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getString(PREF_KEY, null)

    /** Whether a valid key has been activated on this phone. */
    fun isActivated(context: Context): Boolean = savedKey(context)?.let(::isValid) == true

    /** Checks [input] and, if it is valid, stores it so the app opens straight to the home screen. */
    fun activate(context: Context, input: String): Boolean {
        if (!isValid(input)) return false
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PREF_KEY, input.trim())
            .apply()
        return true
    }

    /** Crockford base32 decode: 20 characters carry 12 bytes with 4 zero padding bits. */
    private fun base32Decode(text: String): ByteArray? {
        var bits = 0
        var value = 0
        val out = ArrayList<Byte>(TOTAL_BYTES)
        for (ch in text) {
            val index = ALPHABET.indexOf(ch)
            if (index < 0) return null
            value = (value shl 5) or index
            bits += 5
            if (bits >= 8) {
                bits -= 8
                out.add(((value ushr bits) and 0xFF).toByte())
            }
        }
        if (out.size != TOTAL_BYTES) return null
        if (bits > 0 && (value and ((1 shl bits) - 1)) != 0) return null
        return out.toByteArray()
    }
}
