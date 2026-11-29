package com.wasimaster.wmkeyboard.core.script

/**
 * Why a language was suggested. The UI turns this into a one-line reason, so
 * a suggestion never looks like it came out of nowhere.
 */
enum class SuggestionReason {
    /** It is one of the languages the phone itself is set to. */
    SYSTEM_LANGUAGE,

    /** It is widely typed where the phone is (SIM country, or the locale's region). */
    REGION,

    /** Nothing on the device said anything useful, so this is the safe default. */
    FALLBACK,
}

/**
 * A language WM Keyboard thinks the user probably wants, with the signal that
 * put it there. [regionCode] is set only for [SuggestionReason.REGION], and is
 * an ISO-3166 alpha-2 code the caller can turn into a country name.
 */
data class SuggestedLanguage(
    val language: LanguageDef,
    val reason: SuggestionReason,
    val regionCode: String? = null,
)

/**
 * What the device told us about where it is and what it speaks.
 *
 * Deliberately a plain data class of strings rather than Android types, so the
 * ranking below is pure and testable. `DeviceLanguageSignals.read(context)`
 * (in the Android source set) is what actually fills it in.
 *
 * @param systemLocales BCP-47 tags from the phone's language list, most
 *   preferred first.
 * @param regionCodes ISO-3166 alpha-2 codes, most trustworthy first — the SIM's
 *   country, then the phone's time zone, then the locale's region, which is
 *   often just whatever shipped with the ROM. Only the first one that has
 *   anything to offer is used; see [LanguageSuggestions.suggest].
 */
data class DeviceLanguageSignals(
    val systemLocales: List<String> = emptyList(),
    val regionCodes: List<String> = emptyList(),
)

/**
 * Turns what the device knows about itself into a ranked list of languages to
 * offer, the way Gboard's "suggested" languages work.
 *
 * The only signals used are ones already on the device and free of permissions:
 * the phone's own language list, and its region. Nothing is read from what the
 * user has typed, and nothing leaves the device.
 */
object LanguageSuggestions {

    /** How many suggestions the pickers show before falling back to search. */
    const val DEFAULT_LIMIT = 6

    /**
     * How many layouts a fresh install starts with. Enough for a bilingual
     * phone plus English, without handing someone a switch cycle they have to
     * prune before they can type.
     */
    private const val SEED_LIMIT = 4

    /**
     * Ranks languages to offer, best first, skipping anything in [exclude]
     * (normally the languages already enabled).
     *
     * Order is signal strength: every system language first, in the phone's own
     * preference order, then the region's languages. A language the user has
     * actually chosen in Android beats one merely common where they are.
     *
     * Only *one* region is ever read — the first in [DeviceLanguageSignals]
     * that has something to offer. The regions disagree more often than they
     * agree: a phone set to English (United Kingdom) sitting in Dhaka carries
     * both BD and GB, and reading both buried Bengali under Welsh, Irish and
     * Scottish Gaelic. The SIM and the time zone say where the phone is; the
     * locale's region frequently says only which ROM it shipped with.
     */
    fun suggest(
        signals: DeviceLanguageSignals,
        exclude: Set<String> = emptySet(),
        limit: Int = DEFAULT_LIMIT,
    ): List<SuggestedLanguage> {
        val seen = HashSet(exclude)
        val out = ArrayList<SuggestedLanguage>(limit)

        // A language with no layout can't be enabled, so it can't be suggested
        // either — which also keeps a typo in the region table below invisible
        // rather than offering an "Unknown" row.
        fun add(language: LanguageDef?, reason: SuggestionReason, region: String? = null) {
            if (language == null || language.layoutIds.isEmpty()) return
            if (out.size < limit && seen.add(language.id)) {
                out += SuggestedLanguage(language, reason, region)
            }
            // Someone who wants Bengali on a phone very often wants Banglish
            // too, and would otherwise have to know the word to search for it.
            // Straight after its own language, so the pair reads as a pair —
            // and offered even when the language itself was skipped, since
            // somebody already typing Bengali is exactly who wants Banglish.
            val romanized = romanizedOf(language.id) ?: return
            if (out.size < limit && seen.add(romanized.id)) {
                out += SuggestedLanguage(romanized, reason, region)
            }
        }

        for (tag in signals.systemLocales) {
            add(LanguageRegistry.byLocale(tag), SuggestionReason.SYSTEM_LANGUAGE)
        }
        for (region in signals.regionCodes) {
            val code = region.uppercase()
            val before = out.size
            for (id in REGION_LANGUAGES[code].orEmpty()) {
                add(LanguageRegistry.byId(id), SuggestionReason.REGION, code)
            }
            if (out.size > before) break
        }
        // Never hand back an empty list: a picker with no suggestions is worse
        // than one suggesting the language every layout can fall back to.
        if (out.isEmpty() && ENGLISH_ID !in exclude) {
            out += SuggestedLanguage(LanguageRegistry.byId(ENGLISH_ID), SuggestionReason.FALLBACK)
        }
        return out
    }

    /**
     * The layout ids a fresh install should start with, derived from the phone's
     * own language list.
     *
     * Only system languages seed — being in a country is a reason to *offer* a
     * language, not to switch someone's keyboard to it. Each language joins by
     * its first layout; the rest are one tap away in Settings → Languages.
     *
     * English is always included. Partly because it is the fallback for fields
     * that force ASCII (passwords, URLs, `textEmailAddress`), and partly because
     * a phone set to one language is still, overwhelmingly, a phone that types
     * some English. It goes last unless the device actually asked for it.
     */
    fun seedLayoutIds(
        signals: DeviceLanguageSignals,
        limit: Int = SEED_LIMIT,
    ): List<String> {
        val languages = LinkedHashSet<String>()
        for (tag in signals.systemLocales) {
            val language = LanguageRegistry.byLocale(tag)
            if (language != null && language.layoutIds.isNotEmpty()) languages += language.id
            if (languages.size >= limit) break
        }
        languages += ENGLISH_ID
        return languages
            .take(limit)
            .mapNotNull { LanguageRegistry.byId(it).layoutIds.firstOrNull() }
            .distinct()
    }

    /**
     * The "type this language in Latin letters" variant of [id] — Banglish for
     * Bengali, Hinglish for Hindi — or null where there is none.
     *
     * Keyed on the id suffix rather than a table: the registry names every one
     * of them `<language>_rom`, and a new one should not need a second edit
     * here to be suggested.
     */
    private fun romanizedOf(id: String): LanguageDef? {
        if (id.endsWith(ROMANIZED_SUFFIX)) return null
        val romanized = LanguageRegistry.byId(id + ROMANIZED_SUFFIX)
        // byId never throws: an id it does not know comes back as GENERIC.
        return romanized.takeIf { it.id != LanguageRegistry.GENERIC.id && it.layoutIds.isNotEmpty() }
    }

    private const val ENGLISH_ID = "en"

    private const val ROMANIZED_SUFFIX = "_rom"
}

/**
 * Languages widely typed in a given country, most common first.
 *
 * English is left out throughout — it reaches the list through the phone's own
 * language settings, or through the fallback, and repeating it in 90 rows would
 * only crowd out the language someone actually came looking for. Entries are
 * language ids in [LanguageRegistry]; a country with nothing to add beyond
 * English simply isn't listed.
 */
internal val REGION_LANGUAGES: Map<String, List<String>> = mapOf(
    "AE" to listOf("hi"),
    "FJ" to listOf("hi"),
    "IN" to listOf("hi", "ta", "te"),
    "LK" to listOf("ta"),
    "MY" to listOf("ta"),
    "SG" to listOf("ta"),
)
