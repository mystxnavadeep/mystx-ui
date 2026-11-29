package com.wasimaster.wmkeyboard.core.dictionaries

/**
 * One GiellaLT speller the keyboard can fetch: the `noarch-mobile` package of
 * a versioned `speller-<code>/v<version>` release on the language's own
 * repository (github.com/giellalt/lang-<code>), pinned by URL and SHA-256.
 * The package is a zstd tar holding [member], the speller archive, and a
 * `-x-predict` archive the keyboard does not use.
 *
 * Only versioned releases are pinned. GiellaLT's `dev-latest` releases are
 * rebuilt on every commit and drop the previous file, so a pin on one stops
 * working within days; their spellers can still be imported by hand.
 */
data class DivvunSpellerEntry(
    /** The keyboard's language id. */
    val languageId: String,
    /** GiellaLT's ISO 639-3 code, the `lang-<code>` repository. */
    val giellaCode: String,
    val version: String,
    val url: String,
    val sha256: String,
    /** Bytes of the package as downloaded. */
    val packedBytes: Long,
    /** The archive inside it, and its size once unpacked: what the phone keeps. */
    val member: String,
    val unpackedBytes: Long,
    /** SPDX id of the language repository's licence, which the speller is built from. */
    val licence: String,
) {
    /** The repository the speller is built from, for the licence and the source. */
    val sourceUrl: String get() = "https://github.com/giellalt/lang-$giellaCode"
}

/**
 * The GiellaLT spellers the keyboard offers to download, one per language,
 * for the languages it types that GiellaLT has made a versioned release for
 * (checked 2026-10-20). Irish (`speller-gle/v0.2.0`) is left out: its
 * repository states no licence yet.
 *
 * [published] lists the languages GiellaLT builds a speller for at all,
 * versioned or not, so a language's screen can offer the import of one
 * fetched by hand.
 */
object DivvunSpellerCatalog {
    private const val BASE = "https://github.com/giellalt"

    private fun entry(
        languageId: String,
        code: String,
        version: String,
        build: Int,
        sha256: String,
        packedBytes: Long,
        member: String,
        unpackedBytes: Long,
        licence: String,
    ) = DivvunSpellerEntry(
        languageId = languageId,
        giellaCode = code,
        version = version,
        url = "$BASE/lang-$code/releases/download/speller-$code/v$version/" +
            "speller-${code}_$version%2Bbuild.${build}_noarch-mobile.pkt.tar.zst",
        sha256 = sha256,
        packedBytes = packedBytes,
        member = member,
        unpackedBytes = unpackedBytes,
        licence = licence,
    )

    val entries: List<DivvunSpellerEntry> = emptyList()

    private val byLanguage = entries.associateBy { it.languageId }

    fun forLanguage(langId: String): DivvunSpellerEntry? = byLanguage[langId]

    val published: Set<String> = setOf("hi", "te")

    /** Whether [langId]'s screen should offer a GiellaLT speller, to download or to import. */
    fun offers(langId: String): Boolean = langId in byLanguage || langId in published
}
