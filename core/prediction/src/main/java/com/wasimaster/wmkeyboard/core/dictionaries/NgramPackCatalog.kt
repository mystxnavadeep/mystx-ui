package com.wasimaster.wmkeyboard.core.dictionaries

import com.wasimaster.wmkeyboard.core.endpoints.ServiceEndpoints
import com.wasimaster.wmkeyboard.core.endpoints.ServiceRepo

/**
 * One downloadable n-gram pack: corpus bigram/trigram counts for a language,
 * hosted in the data repo next to its wordlists. Files are gzip text, one
 * `word... count` line each, count-descending — the same shape as every
 * other list the repo ships.
 */
class NgramPackEntry(
    /** Language id the pack serves ([com.wasimaster.wmkeyboard.core.language] registry). */
    val languageId: String,
    /** Directory under `data/` in the repo (languages share one, e.g. `bn`). */
    val repoCode: String,
    /** File stem, e.g. `bn_rom_bigrams` -> `data/bn/bn_rom_bigrams.txt.gz`. */
    val bigramStem: String,
    val trigramStem: String,
    /**
     * Roughly what the two files cost to fetch, compressed, for the prompt
     * that asks before downloading them.
     *
     * The *transferred* share, not the published size: the lists are
     * count-descending and the read stops at
     * [NgramPackDownloadManager]'s caps, so English sends about a quarter of
     * its bigram file and an eighth of its trigram one. A pack whose lists are
     * shorter than the caps is simply its full size.
     */
    val approxGzBytes: Long,
) {
    fun bigramUrl(): String = url(bigramStem)
    fun trigramUrl(): String = url(trigramStem)

    /** The two files' names in the data repo, and in a language pack. */
    val bigramFileName: String get() = "$bigramStem.txt.gz"
    val trigramFileName: String get() = "$trigramStem.txt.gz"

    /**
     * Whether this pack replaced an older one published under the same stem
     * without its `_vN` ending (or with a smaller N). An installed copy of an
     * older pack is fetched again, once; see [NgramPackDownloadManager.isCurrent].
     */
    val isRebuilt: Boolean get() = version > 1

    /** The `N` of the stem's `_vN` ending, 1 for a stem without one. */
    private val version: Int
        get() = VERSION.find(bigramStem)?.groupValues?.get(1)?.toInt() ?: 1

    /**
     * The names the pack's two files had in each earlier build, oldest first,
     * for an older language pack: `fr_bigrams.txt.gz` for `fr_bigrams_v2`,
     * and both `af_bigrams` and `af_bigrams_v2` for `af_bigrams_v3`.
     */
    fun legacyFileNames(trigrams: Boolean): List<String> {
        val stem = (if (trigrams) trigramStem else bigramStem).replace(VERSION, "")
        return (1 until version).map { if (it == 1) "$stem.txt.gz" else "${stem}_v$it.txt.gz" }
    }

    /** The data repository, wherever [ServiceRepo.DATA] points. */
    private fun url(stem: String): String =
        ServiceEndpoints.repo(ServiceRepo.DATA).rawUrl("data/$repoCode/$stem.txt.gz")

    private companion object {
        val VERSION = Regex("_v(\\d+)$")
    }
}

/**
 * Every language with a published n-gram pack: English, Bengali and romanized
 * Bengali, the 48 languages the data repo builds from Leipzig corpora, then
 * the ones it builds from HPLT, Sangraha, MADLAD-400, Wikipedia and Tatoeba text.
 * A language id that is not here has no pack to offer.
 */
object NgramPackCatalog {

    val entries: List<NgramPackEntry> = listOf(
        NgramPackEntry(
            languageId = "en",
            repoCode = "en",
            bigramStem = "en_bigrams_v2",
            trigramStem = "en_trigrams_v2",
            approxGzBytes = 3_330_972,
        ),
        NgramPackEntry(
            languageId = "hi",
            repoCode = "hi",
            bigramStem = "hi_bigrams",
            trigramStem = "hi_trigrams",
            approxGzBytes = 1_523_164,
        ),
        NgramPackEntry(
            languageId = "ta",
            repoCode = "ta",
            bigramStem = "ta_bigrams",
            trigramStem = "ta_trigrams",
            approxGzBytes = 1_959_908,
        ),
        NgramPackEntry(
            languageId = "te",
            repoCode = "te",
            bigramStem = "te_bigrams",
            trigramStem = "te_trigrams",
            approxGzBytes = 1_811_671,
        ),
    )

    fun forLanguage(languageId: String): NgramPackEntry? =
        entries.firstOrNull { it.languageId == languageId }

    /** The pack [name] (gzip or not) belongs to, and whether it is the trigram half. */
    fun byFileName(name: String): Pair<NgramPackEntry, Boolean>? {
        val gz = if (name.endsWith(".txt")) "$name.gz" else name
        for (entry in entries) {
            if (entry.bigramFileName == gz) return entry to false
            if (entry.trigramFileName == gz) return entry to true
        }
        for (entry in entries) {
            if (!entry.isRebuilt) continue
            if (gz in entry.legacyFileNames(trigrams = false)) return entry to false
            if (gz in entry.legacyFileNames(trigrams = true)) return entry to true
        }
        return null
    }
}
