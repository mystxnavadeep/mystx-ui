package com.wasimaster.wmkeyboard.core.script

/**
 * Mystx UPI Edition trims all Samsung extras to strictly en, hi, ta, te.
 */
internal object SamsungLanguages {
    val all: List<LanguageDef> = emptyList()
}

internal object SamsungExtraLayouts {
    val byLanguage: Map<String, List<String>> = mapOf(
        "en" to listOf("asset_sam_en_qwerty"),
        "hi" to listOf("asset_sam_hi_alphabetical", "asset_sam_hi_columns"),
        "ta" to listOf("asset_sam_ta_alphabetical", "asset_sam_ta_columns"),
        "te" to listOf("asset_sam_te_alphabetical", "asset_sam_te_columns"),
    )
}
