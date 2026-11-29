package com.wasimaster.wmkeyboard.core.script

import com.wasimaster.wmkeyboard.core.layout.AssetLayouts
import com.wasimaster.wmkeyboard.core.layout.BuiltInLayouts

/**
 * A language the keyboard offers, and everything language-level that used to hang
 * off the `InputMode`/`KeyboardLanguage` enums: the dictionary folder, the
 * dictation/hint locale, which layouts belong to it, and which script it writes.
 *
 * [id] is a stable BCP-47-ish key ("en", "bn", "fr", "sr-Cyrl" …). It doubles as
 * the on-disk name for the language's imported-dictionary folder, so it must not
 * change once shipped. [layoutIds] are the built-in (or asset) layouts grouped
 * under this language on the Languages screen.
 *
 * [bundledDictionary] is true only where the APK actually ships a word list
 * (English, Bengali). Whether a language can be *glided* is deliberately not a
 * flag here: it depends on which layout is showing and whether its keys spell
 * the language, neither of which a language-level constant can know. The IME
 * measures it — see `KeyboardUiState.glideReady`.
 */
data class LanguageDef(
    val id: String,
    val displayName: String,
    val englishName: String,
    val script: ScriptId,
    val localeTag: String,
    val layoutIds: List<String>,
    val bundledDictionary: Boolean = false,
    /**
     * The digit glyphs this language draws and types when the numeral-system
     * setting is left on Auto. Defaults to Latin `0-9`; scripts with their own
     * numerals (Arabic, Persian/Urdu, Bengali/Assamese, the Devanagari
     * languages) set their own. A manual override in settings ignores this.
     */
    val numeralSystem: NumeralSystem = NumeralSystem.LATIN,
    /**
     * The punctuation marks this language keeps a no-break space in *front* of,
     * against the keyboard's general rule that a mark hugs the word before it.
     * Empty for every language that does not do this, which is nearly all of
     * them — see [SpacedPunctuation] for what the exceptions want and why.
     */
    val spacedPunctuation: String = "",
    /**
     * The marks this language keeps a no-break space *after* — the other half
     * of [spacedPunctuation], and empty for the same near-totality of
     * languages. Today only the opening guillemet, in the languages written to
     * the French standard.
     */
    val spacedOpeners: String = "",
    /**
     * Whether a letter's case is part of its spelling rather than a matter of
     * where it stands: Klingon's `q` and `Q` are two different consonants, and
     * `D`, `H`, `I` and `S` are only ever written as capitals. The keyboard
     * then never changes case on its own — no capital at a sentence start, none
     * carried over from the language switched away from — and leaves every
     * capital to the keys and to shift.
     */
    val letterCaseIsSpelling: Boolean = false,
    /**
     * Whether the apostrophe is a letter of the alphabet rather than
     * punctuation: Klingon's glottal stop (`Qapla'`), Lojban's `'` between
     * vowels. A glide then draws it through the `'` key like any other letter,
     * without the "Apostrophe in a glide" setting having to name a key.
     */
    val apostropheIsLetter: Boolean = false,
    /**
     * The marks at the end of the letters page's period key popup, in place of
     * the script's [ScriptDef.periodAlternates]; null takes the script's.
     *
     * Issue #972: Sorani is written in Arabic script but never with the
     * harakat, which only got in the way of the marks a Kurdish typist reaches
     * the key for.
     */
    val periodAlternates: List<String>? = null,
) {
    /** English-language convenience, preserving the old `InputMode.isEnglish` reads. */
    val isEnglish: Boolean get() = id == "en"
}

/**
 * Every language the keyboard offers — English and Bengali remain the two with
 * bundled dictionaries, but the registry now spans dozens of
 * languages picked from Settings → Languages. Lookups are plain map reads — the
 * exhaustive `when`s the old enums forced (`InputMode.language`, `forMode`,
 * `hintedMode`) collapse to these.
 *
 * [byId] never throws: an id this build does not know (an asset or custom layout
 * from a newer version) resolves to a generic Latin language so the keyboard
 * still draws and types, mirroring how an unknown key action degrades.
 */
object LanguageRegistry {

    private val handWritten: List<LanguageDef> = listOf(
        LanguageDef(
            id = "en",
            displayName = "English",
            englishName = "English",
            script = ScriptId.LATIN,
            localeTag = "en-US",
            layoutIds = listOf(
                BuiltInLayouts.QWERTY_ID,
                // Its own id rather than German's: a layout belongs to one
                // language, and English typed on a German grid still wants the
                // English dictionary (#422).
                AssetLayouts.EN_QWERTZ_ID,
                BuiltInLayouts.AZERTY_ID,
                BuiltInLayouts.DVORAK_ID,
                BuiltInLayouts.COLEMAK_ID,
                BuiltInLayouts.WORKMAN_ID,
                BuiltInLayouts.HALMAK_ID,
                BuiltInLayouts.T9_ID,
                BuiltInLayouts.COMPACT_ID,
                AssetLayouts.EN_ONE_ROW_ID,
                AssetLayouts.EN_HEX_QWERTY_ID,
                AssetLayouts.EN_HEX_ABC_ID,
                AssetLayouts.EN_COLEMAK_DH_ID,
                AssetLayouts.EN_NALMY_ID,
                AssetLayouts.EN_SANGALINE_ID,
                AssetLayouts.EN_CLEARFLOW_ID,
                AssetLayouts.EN_KASROZ_ID,
                AssetLayouts.EN_COLEMAK_DH_ANSI_ID,
            ),
            bundledDictionary = true,
        ),

        LanguageDef(
            id = "hi",
            displayName = "हिन्दी · Hindi",
            englishName = "Hindi",
            script = ScriptId.DEVANAGARI,
            localeTag = "hi-IN",
            // InScript leads, so it is still what enabling Hindi gives; the
            // phonetic layout is a choice made on the language's screen.
            layoutIds = listOf(
                BuiltInLayouts.HINDI_ID,
                BuiltInLayouts.HINDI_PHONETIC_ID,
                AssetLayouts.HI_DEVANAGARI_ID,
                AssetLayouts.HI_REMINGTON_GAIL_ID,
                AssetLayouts.HI_COMPACT_ID,
                AssetLayouts.HI_PHONETIC_KEYS_ID,
                AssetLayouts.HI_T9_ID,
                AssetLayouts.HI_PHONETIC_ONE_ROW_ID,
                BuiltInLayouts.HI_TRANSLITERATION_ID,
            ),
            numeralSystem = NumeralSystem.DEVANAGARI,
        ),

        LanguageDef(
            id = "ta",
            displayName = "தமிழ் · Tamil",
            englishName = "Tamil",
            script = ScriptId.TAMIL,
            localeTag = "ta-IN",
            layoutIds = listOf(
                AssetLayouts.TA_TAMIL99_ID,
                BuiltInLayouts.TAMIL_PHONETIC_ID,
                AssetLayouts.TA_INSCRIPT_ID,
                AssetLayouts.TA_ALPHABETIC_ID,
                AssetLayouts.TA_T9_ID,
                AssetLayouts.TA_PHONETIC_ONE_ROW_ID,
                BuiltInLayouts.TA_TRANSLITERATION_ID,
                AssetLayouts.TA_TYPEWRITER_KEYS_ID,
            ),
        ),

        LanguageDef(
            id = "te",
            displayName = "తెలుగు · Telugu",
            englishName = "Telugu",
            script = ScriptId.TELUGU,
            localeTag = "te-IN",
            layoutIds = listOf(
                AssetLayouts.TE_INSCRIPT_ID,
                BuiltInLayouts.TELUGU_PHONETIC_ID,
                AssetLayouts.TE_T9_ID,
                AssetLayouts.TE_PHONETIC_ONE_ROW_ID,
                BuiltInLayouts.TE_TRANSLITERATION_ID,
                AssetLayouts.TE_PHONETIC_KEYS_ID,
                AssetLayouts.TE_APPLE_ID,
                AssetLayouts.TE_KACHATATHAPA_ID,
            ),
        ),
    )

    private val handWrittenMore: List<LanguageDef> = emptyList()

    /**
     * Every language the keyboard knows: the hand-maintained ones above and
     * [CorpusLanguages], then the generated Keyman ones.
     *
     * Declared after [handWritten] because an object's properties initialize in
     * declaration order, and reading one above its own declaration yields null
     * rather than a compile error here — an empty registry that fails much later
     * as a missing language.
     *
     * Hand-written first, and that order is load-bearing: [byLayout] resolves
     * with `putIfAbsent`, so where a converted Keyman layout and a shipped one
     * claim the same id the shipped language wins. That is the right winner — it
     * is the one with a dictionary, an endonym and a deliberately chosen numeral
     * system.
     *
     * Converted layouts for a language we already carry are merged onto that
     * language rather than added as a second entry under the same id. A
     * duplicate id would shadow the hand-written entry in [index], and dropping
     * them instead would leave 290 layouts that no language names — which is to
     * say, that the user cannot reach.
     */
    private val handWrittenAll: List<LanguageDef> = (handWritten + handWrittenMore + CorpusLanguages.all).map { lang ->
        val extra = KeymanLanguages.extraLayoutIds[lang.id].orEmpty() + GboardLanguages.extraLayoutIds[lang.id].orEmpty() +
            SamsungExtraLayouts.byLanguage[lang.id].orEmpty() + RomanizedLanguages.extraLayoutIds[lang.id].orEmpty() +
            PortedLayouts.extraLayoutIds[lang.id].orEmpty() + GridLayouts.extraLayoutIds[lang.id].orEmpty() +
            HandwritingLanguages.layoutIds(lang.id)
        if (extra.isEmpty()) lang else lang.copy(layoutIds = lang.layoutIds + extra)
    }

    /**
     * The generated half: the Keyman languages with whatever Gboard's and
     * Samsung's keyboards add to them, then the languages only Gboard has, then
     * the languages only Samsung has.
     */
    private val generatedAll: List<LanguageDef> by lazy {
        ((
            KeymanLanguages.all.map { lang ->
                val extra = GboardLanguages.extraLayoutIds[lang.id]
                if (extra.isNullOrEmpty()) lang else lang.copy(layoutIds = lang.layoutIds + extra)
            } + GboardLanguages.all
        ).map { lang ->
            val extra = SamsungExtraLayouts.byLanguage[lang.id].orEmpty() + RomanizedLanguages.extraLayoutIds[lang.id].orEmpty() +
                PortedLayouts.extraLayoutIds[lang.id].orEmpty() + GridLayouts.extraLayoutIds[lang.id].orEmpty()
            if (extra.isEmpty()) lang else lang.copy(layoutIds = lang.layoutIds + extra)
        } + SamsungLanguages.all + RomanizedLanguages.all).map { lang ->
            val pad = HandwritingLanguages.layoutIds(lang.id)
            if (pad.isEmpty()) lang else lang.copy(layoutIds = lang.layoutIds + pad)
        }
    }

    val all: List<LanguageDef> by lazy { handWrittenAll + generatedAll }

    /** The stand-in for an id this build does not recognise. Never surfaced in UI. */
    val GENERIC: LanguageDef = LanguageDef(
        id = "und",
        displayName = "Unknown",
        englishName = "Unknown",
        script = ScriptId.LATIN,
        localeTag = "und",
        layoutIds = emptyList(),
    )

    private val index: Map<String, LanguageDef> = handWrittenAll.associateBy { it.id }

    private val byLayout: Map<String, LanguageDef> = buildMap {
        for (lang in handWrittenAll) for (layoutId in lang.layoutIds) putIfAbsent(layoutId, lang)
    }

    /**
     * The generated half's two indexes, built only if something asks for a
     * language or a layout the hand-written half does not have.
     *
     * The split is a cold-start cost, not a design preference. Building the 481
     * Keyman entries runs an initializer ART refuses to compile (past its
     * 10,000-instruction ceiling, so interpreted every process start) and keeps
     * their defs, layout lists and two map's worth of entries resident — in the
     * keyboard's process, which typically types one language and will never
     * name any of them. Nothing above this line reaches them, so a user who has
     * no Keyman layout enabled never pays for the table at all.
     *
     * Hand-written entries win a collision here where the merged map let the
     * generated ones shadow them. That is the documented intent either way (see
     * [all]) — `extraLayoutIds` exists precisely so a converted layout for a
     * language we already carry joins that entry instead of replacing it — and
     * `LanguageRegistryTest` holds the ids apart.
     */
    private val keymanIndex: Map<String, LanguageDef> by lazy {
        generatedAll.associateBy { it.id }
    }

    private val keymanByLayout: Map<String, LanguageDef> by lazy {
        buildMap {
            for (lang in generatedAll) for (layoutId in lang.layoutIds) putIfAbsent(layoutId, lang)
        }
    }

    fun byId(id: String): LanguageDef =
        index[id] ?: keymanIndex[id] ?: KeymanLanguages.mergedInto[id]?.let(index::get) ?: GENERIC

    /**
     * The language whose primary subtag matches a BCP-47 tag ("fr-FR" → French,
     * "en" → English), for `hintLocales` and OS subtype locales. Null when no
     * offered language matches — the caller decides the fallback.
     */
    fun byLocale(tag: String): LanguageDef? {
        val primary = tag.replace('_', '-').substringBefore('-').lowercase()
        if (primary.isEmpty()) return null
        fun match(lang: LanguageDef) =
            lang.id == primary || lang.localeTag.substringBefore('-').lowercase() == primary
        // Hand-written first, which is the order the merged list had, so the
        // answer is unchanged — but a tag one of them matches never builds the
        // generated half.
        return handWrittenAll.firstOrNull(::match) ?: generatedAll.firstOrNull(::match)
    }

    /**
     * The language a built-in layout id belongs to. Custom/asset layouts carry
     * their own `langId` on the spec and should resolve through that instead;
     * this covers the built-in ids the UI lists.
     */
    fun languageOf(layoutId: String): LanguageDef =
        byLayout[layoutId] ?: keymanByLayout[layoutId] ?: GENERIC
}
