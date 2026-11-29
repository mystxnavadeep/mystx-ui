package com.wasimaster.wmkeyboard.core.emoji

import com.wasimaster.wmkeyboard.core.script.LanguageRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The generated catalogue of downloadable emoji dictionaries. Guards the
 * invariants `tools/emoji/generate_dict_catalog.py` enforces, so a hand-edit
 * or a bad regeneration fails here rather than on a device.
 */
class EmojiDictCatalogTest {

    @Test fun coversTheFourLanguages() {
        assertEquals(4, EmojiDictCatalog.entries.size)
    }

    @Test fun everyEntryNamesALanguageTheAppKnows() {
        val known = LanguageRegistry.all.mapTo(HashSet()) { it.id }
        val strangers = EmojiDictCatalog.entries.map { it.languageId }.filterNot { it in known }
        assertEquals("catalogue names languages the registry doesn't", emptyList<String>(), strangers)
    }

    @Test fun oneEntryPerLanguage() {
        val ids = EmojiDictCatalog.entries.map { it.languageId }
        assertEquals(ids.distinct().size, ids.size)
    }

    /** A pack this small is an upstream stub; offering it would change nothing. */
    @Test fun everyEntryIsWorthDownloading() {
        val stubs = EmojiDictCatalog.entries.filter { it.emojiCount < 100 }
        assertEquals(emptyList<EmojiDictEntry>(), stubs)
        assertTrue(EmojiDictCatalog.entries.all { it.approxGzBytes > 0 })
    }

    @Test fun urlsPointAtTheDataRepo() {
        for (entry in EmojiDictCatalog.entries) {
            assertTrue(
                "bad url ${entry.url}",
                entry.url.startsWith("https://raw.githubusercontent.com/wasi-master/wmkeyboard-data/"),
            )
            assertTrue("bad url ${entry.url}", entry.url.endsWith("_emoji.json.gz"))
            // The file lives in its folder, named after its code.
            assertTrue("bad url ${entry.url}", "/${entry.repoDir}/${entry.repoCode}_" in entry.url)
        }
    }

    /** The repo spells Norwegian `no`; the registry calls it `nb`. */
    @Test fun lookupsAnswerForKnownAndUnknownLanguages() {
        assertTrue(EmojiDictCatalog.has("hi"))
        assertEquals("hi", EmojiDictCatalog.forLanguage("hi")?.repoCode)
        assertEquals("te", EmojiDictCatalog.forLanguage("te")?.repoCode)
        assertNull(EmojiDictCatalog.forLanguage("zzz"))
        assertTrue(!EmojiDictCatalog.has("zzz"))
    }
}
