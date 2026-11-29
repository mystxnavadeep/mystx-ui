package com.wasimaster.wmkeyboard.core.script

/**
 * The 3x3 flick grids shipped in Mystx UPI Edition (strictly en and hi).
 */
internal object GridLayouts {

    val extraLayoutIds: Map<String, List<String>> = mapOf(
        "en" to listOf(
            "asset_en_flick", "asset_en_cs_thumbkey", "asset_en_de_nl_thumbkey", "asset_en_de_thumbkey",
            "asset_en_ee_thumbkey", "asset_en_eo_thumbkey", "asset_en_es_ca_thumbkey", "asset_en_europe_thumbkey",
            "asset_en_hr_messagease", "asset_en_it_thumbkey", "asset_en_la_thumbkey", "asset_en_lv_thumbkey",
            "asset_en_mi_thumbkey", "asset_en_nb_thumbkey", "asset_en_pl_thumbkey", "asset_en_ro_thumbkey",
            "asset_en_sk_thumbkey", "asset_en_thumbkey", "asset_en_tl_messagease",
        ),
        "hi" to listOf("asset_hi_thumbkey"),
    )
}
