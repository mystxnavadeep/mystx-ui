package com.wasimaster.wmkeyboard.core.dictionaries

import androidx.annotation.StringRes
import com.wasimaster.wmkeyboard.core.endpoints.ServiceEndpoints
import com.wasimaster.wmkeyboard.core.endpoints.ServiceRepo
import com.wasimaster.wmkeyboard.prediction.R

/**
 * Where a downloadable word list comes from. A language can have one of each,
 * and the one listed first here is the one it downloads unless the user picks
 * the other ([DictionaryCatalog.preferred]).
 */
enum class WordlistSource(@StringRes val labelRes: Int, @StringRes val detailRes: Int) {
    /**
     * AOSP LatinIME's own lists (Apache-2.0), for the 23 languages Android's
     * keyboard shipped one for, plus Canadian and Australian English respelled
     * from them. Curated rather than counted: a couple of
     * hundred thousand words with the names, typos and subtitle noise of a
     * counted list mostly gone. Their frequencies are AOSP's 0..255 log scale,
     * which the downloader turns back into counts
     * ([com.wasimaster.wmkeyboard.core.prediction.AospScores.listCount]).
     */
    AOSP(R.string.core_pred_wordlist_source_aosp_label, R.string.core_pred_wordlist_source_aosp_detail),

    /** Counted from subtitles and web text: every language the repo covers, and far more words each. */
    FREQUENCY(R.string.core_pred_wordlist_source_frequency_label, R.string.core_pred_wordlist_source_frequency_detail),
}

/**
 * One downloadable wordlist from the wmkeyboard-data repo
 * (https://github.com/wasi-master/wmkeyboard-data). Each is a gzipped
 * `word<space>count` list sorted by descending frequency, which is what lets
 * the downloader stop reading after the user's chosen word cap instead of
 * transferring the whole file (Thai is 41 MB compressed; the first 150k words
 * are a fraction of that).
 */
data class DictionaryEntry(
    /** Stable key for status maps and UI (== [languageId] except `pt_br`). */
    val id: String,
    /** [com.wasimaster.wmkeyboard.core.script.LanguageRegistry] id it serves. */
    val languageId: String,
    /** Directory/file stem in the data repo (`de` -> `data/de/de_full.txt.gz`). */
    val repoCode: String,
    /** Total lines in the full repo list (the cap trims this). */
    val totalWordCount: Int,
    /** Compressed size of the full file — progress denominator upper bound. */
    val approxGzBytes: Long,
    /** Label distinguishing two entries for one language ("Europe"/"Brazil"). */
    @StringRes val variantRes: Int? = null,
    /**
     * Which file under `data/$repoCode/` this entry downloads: `"full"` (the
     * ordinary native-script list), `"rom"` (a romanized/Latin-script
     * transliteration list — its own selectable language, e.g. "Bengali
     * (Romanized)", not a variant of the native-script entry) or `"latn"`
     * (a language's other script, written as such: Tachelhit's Latin list).
     */
    val suffix: String = "full",
    /**
     * Overrides the filename stem (`${repoCode}_$suffix` by default) for the
     * rare file whose name does not match its own folder — the repo's Russian
     * romanized list lives at `data/ru/russian_rom.txt.gz`, not `ru_rom.txt.gz`.
     */
    val fileStem: String? = null,
    /** Which kind of list this is, and so how its frequencies read. */
    val source: WordlistSource = WordlistSource.FREQUENCY,
    /**
     * Names this list was published under before [fileName], which the data
     * repo keeps for the app versions that still fetch them (`bn_full.txt.gz`
     * before `bn_full_v2.txt.gz`). A language pack carries both; see
     * [DictionaryCatalog.byLegacyFileName].
     */
    val legacyFileNames: List<String> = emptyList(),
    /**
     * The count a list gives the words its source text never used, when it
     * keeps them at all: they sit after every counted word, all tied and in
     * alphabetical order, so they have no rank for a size to cut by. A capped
     * size takes none of them and only [DictionaryCatalog.DictionarySize.ALL]
     * reads them. Bangla's list carries 203,382 such words at 2 (its counts
     * were shifted up by 2 so they survive the noise cut).
     */
    val unseenCount: Int? = null,
) {
    /** The list's file name in the data repo, and in a language pack. */
    val fileName: String get() = "${fileStem ?: "${repoCode}_$suffix"}.txt.gz"

    /** Where the list is fetched from: the data repository, wherever [ServiceRepo.DATA] points. */
    val url: String
        get() = ServiceEndpoints.repo(ServiceRepo.DATA).rawUrl("data/$repoCode/$fileName")
}

/**
 * The downloadable wordlists for every language the registry knows and the data
 * repo covers (over 300 of them; identity mapping except Wikipedia-style codes:
 * `roa_rup`->`rup`, `mhr`->`chm`, `bxr`->`bua`, `nrm`->`nrf`, and `pt`/`pt_br`
 * both feeding `pt`). Regenerate the table against a fresh repo checkout with
 * a directory listing — sizes and counts are display/progress hints, not
 * checksums, so drift is harmless.
 */
object DictionaryCatalog {

    /**
     * User-selectable download size: how many of the most frequent words to
     * keep. [ALL] takes every word the list yields, however many that is — its
     * cap is the entry's own [keptWords], not a number chosen here.
     */
    enum class DictionarySize(@StringRes val labelRes: Int, val wordCap: Int) {
        SMALL(R.string.core_pred_wordlist_size_small_label, 50_000),
        MEDIUM(R.string.core_pred_wordlist_size_medium_label, 150_000),
        LARGE(R.string.core_pred_wordlist_size_large_label, 300_000),
        ALL(R.string.core_pred_wordlist_size_all_label, Int.MAX_VALUE),
    }

    /**
     * The most words a download of [entry] can keep: its line count less the
     * noise tail the downloader cuts (every word counted once) and the lines
     * that are not one word. Hindi's list has 242,911 lines and yields 81,289.
     * From [DictionaryKeptCounts]; the line count for a list not measured yet.
     */
    fun keptWords(entry: DictionaryEntry): Int =
        DictionaryKeptCounts.of(entry)?.words ?: entry.totalWordCount

    /**
     * Words [size] actually keeps of [entry]: never more than the list yields,
     * all of it at every size for a list with no counts to rank by, which the
     * downloader takes whole (see [WordlistDownloadManager]), and none of the
     * unranked words ([DictionaryEntry.unseenCount]) below [DictionarySize.ALL].
     */
    fun wordCap(entry: DictionaryEntry, size: DictionarySize): Int {
        val kept = DictionaryKeptCounts.of(entry)
        if (kept?.flat == true) return kept.words
        if (size == DictionarySize.ALL) return keptWords(entry)
        return minOf(size.wordCap, kept?.ranked ?: keptWords(entry))
    }

    /**
     * Roughly what [entry] transfers at [size]. A capped download stops partway
     * through the file, so this scales what the whole kept list costs by the
     * share of it read.
     */
    fun approxBytes(entry: DictionaryEntry, size: DictionarySize): Long {
        val kept = DictionaryKeptCounts.of(entry)
        val words = kept?.words ?: entry.totalWordCount
        val bytes = kept?.bytes ?: entry.approxGzBytes
        return bytes * wordCap(entry, size) / words.coerceAtLeast(1)
    }

    private fun entry(
        id: String,
        languageId: String,
        repoCode: String,
        totalWordCount: Int,
        approxGzBytes: Long,
        @StringRes variantRes: Int? = null,
        suffix: String = "full",
        fileStem: String? = null,
        legacyFileNames: List<String> = emptyList(),
        unseenCount: Int? = null,
    ) = DictionaryEntry(
        id, languageId, repoCode, totalWordCount, approxGzBytes, variantRes, suffix, fileStem,
        legacyFileNames = legacyFileNames, unseenCount = unseenCount,
    )

    /**
     * Bangla's list with corpus counts. `bn_full.txt.gz` said 1 for every word;
     * it stays published, unchanged, for the versions that fetch it.
     */
    private fun aosp(
        id: String,
        languageId: String,
        repoCode: String,
        totalWordCount: Int,
        approxGzBytes: Long,
        @StringRes variantRes: Int? = null,
        fileStem: String? = null,
        legacyFileNames: List<String> = emptyList(),
    ) = DictionaryEntry(
        id, languageId, repoCode, totalWordCount, approxGzBytes, variantRes,
        suffix = "aosp", fileStem = fileStem, source = WordlistSource.AOSP,
        legacyFileNames = legacyFileNames,
    )

    val entries: List<DictionaryEntry> = listOf(
        entry("en", "en", "en", 1_636_178, 6_753_423L),
        entry("hi", "hi", "hi", 242_911, 1_313_058L),
        entry("ta", "ta", "ta", 1_874_722, 7_756_983L),
        entry("te", "te", "te", 393_342, 2_061_715L),
        aosp(
            "en_aosp", "en", "en", 160_668, 748_505L,
            variantRes = R.string.core_pred_wordlist_variant_us_label,
        ),
        aosp(
            "en_gb_aosp", "en", "en", 157_423, 734_107L,
            variantRes = R.string.core_pred_wordlist_variant_uk_label, fileStem = "en_gb_aosp",
        ),
        aosp(
            "en_ca_aosp", "en", "en", 160_541, 748_592L,
            variantRes = R.string.core_pred_wordlist_variant_canada_label, fileStem = "en_ca_aosp",
        ),
        aosp(
            "en_au_aosp", "en", "en", 157_418, 732_940L,
            variantRes = R.string.core_pred_wordlist_variant_australia_label, fileStem = "en_au_aosp",
        ),
    )

    init {
        check(entries.map { it.id }.toSet().size == entries.size) { "entry ids must be unique" }
    }

    fun byId(id: String): DictionaryEntry? = entries.firstOrNull { it.id == id }

    /**
     * The entry whose list is called [name], gzip or not (`de_full.txt.gz`,
     * `de_full.txt`). Several entries can share a file only by sharing a
     * language, so the first is as good as any.
     */
    fun byFileName(name: String): DictionaryEntry? {
        val gz = if (name.endsWith(".txt")) "$name.gz" else name
        return entries.firstOrNull { it.fileName == gz }
    }

    /**
     * The entry that once published its list as [name] (see
     * [DictionaryEntry.legacyFileNames]), gzip or not. An offline import takes
     * such a file only when it was not given the current one beside it.
     */
    fun byLegacyFileName(name: String): DictionaryEntry? {
        val gz = if (name.endsWith(".txt")) "$name.gz" else name
        return entries.firstOrNull { gz in it.legacyFileNames }
    }

    fun forLanguage(langId: String): List<DictionaryEntry> =
        entries.filter { it.languageId == langId }

    /**
     * The list [langId] downloads unless the user picks another: its AOSP list
     * where it has one, else its counted list, and of either the first region
     * listed (Europe for Portuguese, the US for English).
     */
    fun preferred(langId: String): DictionaryEntry? {
        val lists = forLanguage(langId)
        if (langId in COUNTED_FIRST) lists.firstOrNull { it.source == WordlistSource.FREQUENCY }?.let { return it }
        return lists.minByOrNull { it.source.ordinal }
    }

    /**
     * The list [langId] downloads by itself on a metered connection: the
     * [preferred] one when it is small enough to fetch without asking
     * ([METERED_LIST_BYTES], which every AOSP list is), else the language's
     * smallest list under that size, else none. A language with no word list
     * has no suggestions and no glide typing at all, which is a worse thing
     * to wait for Wi-Fi with than a megabyte is to spend.
     */
    fun preferredOnMetered(langId: String): DictionaryEntry? {
        preferred(langId)?.takeIf { it.approxGzBytes <= METERED_LIST_BYTES }?.let { return it }
        return forLanguage(langId).filter { it.approxGzBytes <= METERED_LIST_BYTES }.minByOrNull { it.approxGzBytes }
    }

    /** The largest download a metered connection is spent on unasked: 2 MB. */
    const val METERED_LIST_BYTES = 2_000_000L

    /**
     * Languages whose counted list is the better default. AOSP's Turkish
     * list was counted from encyclopedia stubs: `köy` (village) and
     * `muhtarlık` are among its ten commonest words, and `m` completes to
     * *muhtarlık, müzik, merkezi*. On everyday Turkish sentences it knew 89%
     * of the words typed and saved 25% of the keystrokes; the counted list
     * knew 97% and saved 32%.
     */
    private val COUNTED_FIRST = emptySet<String>()

    /**
     * Whether the list downloaded as [entryId] is a curated one (AOSP's):
     * every entry a word, none of a counted list's typos. Null, an id this
     * catalog no longer has, and a counted list are not.
     */
    fun isCurated(entryId: String?): Boolean =
        entryId != null && entries.firstOrNull { it.id == entryId }?.source == WordlistSource.AOSP
}
