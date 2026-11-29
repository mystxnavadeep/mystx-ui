package com.wasimaster.wmkeyboard.core.selection

import com.wasimaster.wmkeyboard.core.script.NumeralSystem

/**
 * Digits written in another script, read back as the ASCII ones.
 *
 * `mapDigits` in `Numerals.kt` only goes the other way: it localises what the
 * keyboard commits. This is the inverse, for a selection that arrived in
 * Bengali, Devanagari or Arabic-Indic figures and is wanted as `0-9`. The
 * table is every [NumeralSystem] the keyboard can type, with `Character.digit`
 * behind it for any other Unicode digit (fullwidth, Gujarati, Tamil) so the
 * chip never leaves a figure it recognised half converted.
 */
object DigitScripts {

    /** Local glyph codepoint -> ASCII digit, for every numeral system the keyboard knows. */
    private val ascii: Map<Int, Char> = buildMap {
        for (system in NumeralSystem.entries) {
            val digits = system.digits ?: continue
            var i = 0
            var index = 0
            while (i < digits.length) {
                val cp = digits.codePointAt(i)
                put(cp, '0' + index++)
                i += Character.charCount(cp)
            }
        }
    }

    /**
     * The lowest code point of any non-ASCII digit (Arabic-Indic zero). Every
     * character below it is answered without a map lookup, which is what
     * keeps the scan over a 4,000-character selection cheap.
     */
    private const val FIRST_FOREIGN = 0x0660

    /** The value of [cp] as a digit in any script, or -1. */
    fun digitValue(cp: Int): Int {
        if (cp in '0'.code..'9'.code) return cp - '0'.code
        if (cp < FIRST_FOREIGN) return -1
        ascii[cp]?.let { return it - '0' }
        return if (Character.isDigit(cp)) Character.digit(cp, 10) else -1
    }

    /** The value of [c] as a digit in any script, or -1. */
    fun digitValue(c: Char): Int = digitValue(c.code)

    /** Whether [text] holds a digit that is not already `0-9`. */
    fun hasForeignDigits(text: CharSequence): Boolean {
        var i = 0
        while (i < text.length) {
            val cp = Character.codePointAt(text, i)
            if (cp >= FIRST_FOREIGN && digitValue(cp) >= 0) return true
            i += Character.charCount(cp)
        }
        return false
    }

    /** [text] with every foreign digit replaced by its ASCII value, or null when there is none. */
    fun toAsciiDigits(text: String): String? {
        if (!hasForeignDigits(text)) return null
        val out = StringBuilder(text.length)
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAt(i)
            val value = if (cp >= FIRST_FOREIGN) digitValue(cp) else -1
            if (value >= 0) out.append('0' + value) else out.appendCodePoint(cp)
            i += Character.charCount(cp)
        }
        return out.toString()
    }
}
