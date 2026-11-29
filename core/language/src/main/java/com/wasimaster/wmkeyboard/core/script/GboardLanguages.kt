package com.wasimaster.wmkeyboard.core.script

/**
 * Mystx UPI Edition trims all Gboard extras to strictly en, hi, ta, te.
 */
object GboardLanguages {
    val all: List<LanguageDef> = emptyList()

    val extraLayoutIds: Map<String, List<String>> = mapOf(
        "en" to listOf("asset_gb_en_english_philippines", "asset_gb_en_pcqwerty"),
        "hi" to listOf("asset_gb_hi_hindi_10key_a"),
        "ta" to listOf("asset_gb_ta_tamil", "asset_gb_ta_tamil_phonetic"),
        "te" to listOf("asset_gb_te_telugu_india"),
    )
}
