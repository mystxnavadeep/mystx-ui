package com.wasimaster.wmkeyboard.core.emoji

import com.wasimaster.wmkeyboard.core.endpoints.ServiceEndpoints
import com.wasimaster.wmkeyboard.core.endpoints.ServiceRepo

/**
 * One downloadable emoji dictionary from the wmkeyboard-data repo
 * (https://github.com/wasi-master/wmkeyboard-data): the names and search
 * keywords one language uses for the emoji the app already carries, so emoji
 * search works in it.
 *
 * The payload is a gzipped JSON array of
 * `{ emoji, name, keywords[], category }`, derived from Unicode CLDR
 * annotations via KDE/kemoji. Banglish is the one pack built rather than
 * imported: the Bengali pack's keywords in the Latin spellings people chat
 * in, with the English ones alongside (`scripts/build_bn_rom_emoji.py` in the
 * data repo). Unlike a word list it is small enough to take
 * whole — the largest is 112 KB compressed — so there is no size tier and no
 * early abort.
 */
data class EmojiDictEntry(
    /** [com.wasimaster.wmkeyboard.core.script.LanguageRegistry] id it serves. */
    val languageId: String,
    /** How many emoji the pack names; shown before downloading. */
    val emojiCount: Int,
    /** Compressed size of the file — the progress denominator. */
    val approxGzBytes: Long,
    /** File stem in the data repo; equal to [languageId] unless the repo
     * spells it differently (`no` for Norwegian Bokmål). */
    val repoCode: String = languageId,
    /** Folder in the data repo; equal to [repoCode] unless the pack lives
     * with a parent language's files (Banglish `bn_rom` sits in `bn/`). */
    val repoDir: String = repoCode,
) {
    /** The pack's file name in the data repo, and in a language pack. */
    val fileName: String get() = "${repoCode}_emoji.json.gz"

    /** The data repository, wherever [ServiceRepo.DATA] points. */
    val url: String
        get() = ServiceEndpoints.repo(ServiceRepo.DATA).rawUrl("data/$repoDir/$fileName")
}

/**
 * The downloadable emoji dictionary for every language the registry knows and
 * the data repo covers.
 *
 * 131 of the repo's 142: the codes it spells differently are remapped (`no` ->
 * `nb`, `blo` -> the Keyman `blo-Latn`; several packs also serve the Keyman
 * codes for the same language, `pes-Arab` and `prs` reading `fa`'s), its exact
 * duplicates are dropped
 * (`fil` == `tl`, `pt_br` == `pt`, `zh_cn` == `zh`), and so are `zh_tw`, which
 * the app has no entry for, and the seven packs the upstream
 * data leaves all but empty — `bgn`, `ceb`, `ckb`, `mni`, `su`, `syr` and
 * `vec` carry between 1 and 16 emoji, so offering them would be offering a
 * download that changes nothing.
 *
 * Counts and sizes are display and progress hints, not checksums, so drift
 * against a newer repo is harmless. Regenerate with
 * `tools/emoji/generate_dict_catalog.py`.
 */
object EmojiDictCatalog {

    private fun entry(
        languageId: String,
        emojiCount: Int,
        approxGzBytes: Long,
        repoCode: String = languageId,
        repoDir: String = repoCode,
    ) = EmojiDictEntry(languageId, emojiCount, approxGzBytes, repoCode, repoDir)

    val entries: List<EmojiDictEntry> = listOf(
        entry("en", 3943, 74253L),
        entry("hi", 3942, 93378L),
        entry("ta", 3943, 93893L),
        entry("te", 3943, 111806L),
    )

    init {
        check(entries.map { it.languageId }.toSet().size == entries.size) {
            "one emoji dictionary per language"
        }
    }

    fun forLanguage(langId: String): EmojiDictEntry? =
        entries.firstOrNull { it.languageId == langId }

    /** True when [langId] has a dictionary worth offering. */
    fun has(langId: String): Boolean = forLanguage(langId) != null

    /** The entry whose pack is called [name], gzip or not (`de_emoji.json.gz`, `de_emoji.json`). */
    fun byFileName(name: String): EmojiDictEntry? {
        val gz = if (name.endsWith(".json")) "$name.gz" else name
        return entries.firstOrNull { it.fileName == gz }
    }
}
