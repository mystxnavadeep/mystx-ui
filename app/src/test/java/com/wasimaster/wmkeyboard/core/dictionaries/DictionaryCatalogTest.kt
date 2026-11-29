package com.wasimaster.wmkeyboard.core.dictionaries

import com.wasimaster.wmkeyboard.core.script.LanguageRegistry
import com.wasimaster.wmkeyboard.prediction.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Sanity checks over the hardcoded wordlist catalog: every entry must point at
 * a language the registry actually has (else its download row could never be
 * shown, or worse, its dictionary would load for nothing), and ids/urls must
 * be well-formed since the store keys directories by them.
 */
class DictionaryCatalogTest {

    @Test
    fun everyEntryTargetsARegisteredLanguage() {
        val known = LanguageRegistry.all.mapTo(HashSet()) { it.id }
        for (entry in DictionaryCatalog.entries) {
            assertTrue(
                "catalog entry ${entry.id} targets unknown language ${entry.languageId}",
                entry.languageId in known,
            )
        }
    }

    @Test
    fun idsAreUniqueAndFilesystemSafe() {
        assertEquals(
            DictionaryCatalog.entries.size,
            DictionaryCatalog.entries.map { it.id }.toSet().size,
        )
        for (entry in DictionaryCatalog.entries) {
            assertTrue(
                "id ${entry.id} is not filesystem/url safe",
                entry.id.matches(Regex("[a-z][a-z0-9_]*")),
            )
            assertTrue(entry.repoCode.matches(Regex("[a-z][a-z0-9_]*")))
        }
    }

    @Test
    fun urlsPointAtTheDataRepo() {
        for (entry in DictionaryCatalog.entries) {
            val stem = entry.fileStem ?: "${entry.repoCode}_${entry.suffix}"
            assertEquals(
                "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/HEAD/data/${entry.repoCode}/$stem.txt.gz",
                entry.url,
            )
        }
    }

    @Test
    fun sizesAndCountsArePlausible() {
        // Languages whose *entire* vocabulary is tiny by design — the list is
        // complete, not a truncated scrape, so the size floor does not apply.
        val completeTinyVocabularies = setOf("tok")
        // 4 languages + 4 English AOSP variants = 8 catalog entries
        assertEquals(8, DictionaryCatalog.entries.size)
        for (entry in DictionaryCatalog.entries) {
            assertTrue(
                "${entry.id} word count",
                entry.totalWordCount >= 1000 || entry.id in completeTinyVocabularies,
            )
            assertTrue("${entry.id} gz size", entry.approxGzBytes > 0)
        }
    }

    @Test
    fun sizesPromiseWhatTheDownloadKeeps() {
        val hi = DictionaryCatalog.byId("hi")!!
        assertEquals(81_453, DictionaryCatalog.keptWords(hi))
        assertEquals(50_000, DictionaryCatalog.wordCap(hi, DictionaryCatalog.DictionarySize.SMALL))
        assertEquals(81_453, DictionaryCatalog.wordCap(hi, DictionaryCatalog.DictionarySize.MEDIUM))
        assertEquals(81_453, DictionaryCatalog.wordCap(hi, DictionaryCatalog.DictionarySize.ALL))
        val ta = DictionaryCatalog.byId("ta")!!
        for (size in DictionaryCatalog.DictionarySize.entries) {
            assertEquals(DictionaryCatalog.keptWords(ta), DictionaryCatalog.wordCap(ta, size))
        }
        for (entry in DictionaryCatalog.entries) {
            val small = DictionaryCatalog.approxBytes(entry, DictionaryCatalog.DictionarySize.SMALL)
            val all = DictionaryCatalog.approxBytes(entry, DictionaryCatalog.DictionarySize.ALL)
            assertTrue(entry.id, small in 1..all)
        }
    }

    @Test
    fun everyAospListHasACountedListBesideIt() {
        val aosp = DictionaryCatalog.entries.filter { it.source == WordlistSource.AOSP }
        assertEquals(4, aosp.size)
        for (entry in aosp) {
            assertTrue(
                "${entry.id} has no counted list to switch to",
                DictionaryCatalog.forLanguage(entry.languageId).any { it.source == WordlistSource.FREQUENCY },
            )
            assertTrue(entry.id != entry.languageId)
            assertTrue(entry.url, "_aosp" in entry.url)
        }
    }

    @Test
    fun aospIsPreferredWhereItExists() {
        assertEquals("en_aosp", DictionaryCatalog.preferred("en")?.id)
        assertEquals("hi", DictionaryCatalog.preferred("hi")?.id)
        assertEquals("ta", DictionaryCatalog.preferred("ta")?.id)
        assertEquals("te", DictionaryCatalog.preferred("te")?.id)
        assertEquals(null, DictionaryCatalog.preferred("zzz"))
    }

    @Test
    fun englishAospListsAreTheFourSpellings() {
        val en = DictionaryCatalog.forLanguage("en").filter { it.source == WordlistSource.AOSP }
        assertEquals(
            listOf(
                "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/HEAD/data/en/en_aosp.txt.gz",
                "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/HEAD/data/en/en_gb_aosp.txt.gz",
                "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/HEAD/data/en/en_ca_aosp.txt.gz",
                "https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/HEAD/data/en/en_au_aosp.txt.gz",
            ),
            en.map { it.url },
        )
    }
}
