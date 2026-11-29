package com.wasimaster.wmkeyboard.core.script

/**
 * Mystx UPI Edition trims all Keyman entries to strictly en, hi, ta, te extras.
 */
object KeymanLanguages {

    val all: List<LanguageDef> = emptyList()

    val extraLayoutIds: Map<String, List<String>> = mapOf(
        "en" to listOf(
            "asset_kmn_basic_kbddv",
            "asset_kmn_basic_kbdinen",
            "asset_kmn_basic_kbdir",
            "asset_kmn_basic_kbduk",
            "asset_kmn_basic_kbdus",
            "asset_kmn_basic_kbdusa",
            "asset_kmn_basic_kbdusl",
            "asset_kmn_basic_kbdusr",
            "asset_kmn_basic_kbdusx",
            "asset_kmn_engram",
            "asset_kmn_engram_en",
            "asset_kmn_indigenous_nt",
            "asset_kmn_mitterhofer",
            "asset_kmn_postmodern_english_uk_dualstroke",
            "asset_kmn_postmodern_english_uk_natural",
            "asset_kmn_postmodern_english_us_dualstroke",
            "asset_kmn_postmodern_english_us_natural",
            "asset_kmn_symbolic_logic",
            "asset_kmn_xpert",
        ),
        "hi" to listOf(
            "asset_kmn_basic_kbdindev",
            "asset_kmn_basic_kbdinhin",
            "asset_kmn_common_devanagari",
            "asset_kmn_devanagari_kagapa_phonetic",
            "asset_kmn_gautami_devanagari",
            "asset_kmn_hindi_modular",
            "asset_kmn_itrans_devanagari_hindi",
            "asset_kmn_nlci_devanagari_winscript",
            "asset_kmn_remington_gail",
            "asset_kmn_sil_devanagari_phonetic",
        ),
        "ta" to listOf(
            "asset_kmn_basic_kbdintam",
            "asset_kmn_basic_kbdtam99",
            "asset_kmn_ekwtamil99uni",
            "asset_kmn_gautami_thamizh_tamil",
            "asset_kmn_nlci_tamil_winscript",
            "asset_kmn_thamizha_anjal_paangu",
            "asset_kmn_thamizha_bamini",
            "asset_kmn_thamizha_new_typewriter",
            "asset_kmn_thamizha_tamil99_ext",
            "asset_kmn_vm_tamil_modular",
            "asset_kmn_vm_tamil_typewriter",
        ),
        "te" to listOf(
            "asset_kmn_basic_kbdintel",
            "asset_kmn_lavanya",
            "asset_kmn_nlci_telugu_winscript",
        ),
    )

    val mergedInto: Map<String, String> = emptyMap()
}
