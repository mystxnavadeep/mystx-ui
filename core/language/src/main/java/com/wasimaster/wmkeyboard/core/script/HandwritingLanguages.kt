package com.wasimaster.wmkeyboard.core.script

/**
 * Handwriting pads shipped in Mystx UPI Edition (strictly en, hi, ta, te).
 */
object HandwritingLanguages {

    private val ids: Set<String> = setOf("en", "hi", "ta", "te")

    /** The pad of the language [languageId], or nothing. */
    fun layoutIds(languageId: String): List<String> =
        if (languageId in ids) listOf("asset_hw_$languageId") else emptyList()
}
