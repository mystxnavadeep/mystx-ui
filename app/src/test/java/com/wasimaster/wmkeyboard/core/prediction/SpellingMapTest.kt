package com.wasimaster.wmkeyboard.core.prediction

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpellingMapTest {

    private fun map(text: String) =
        SpellingMap.load(text.byteInputStream(Charsets.UTF_8))

    @Test fun mapsLoanword() {
        val m = map("keyboard\tকিবোর্ড\nchair\tচেয়ার\n")
        assertEquals(listOf("কিবোর্ড"), m.lookup("keyboard"))
        assertEquals(listOf("চেয়ার"), m.lookup("chair"))
        assertTrue(m.contains("keyboard"))
    }

    @Test fun lookupIsCaseInsensitiveAndTrimmed() {
        val m = map("chair\tচেয়ার\n")
        assertEquals(listOf("চেয়ার"), m.lookup("Chair"))
        assertEquals(listOf("চেয়ার"), m.lookup("  CHAIR "))
    }

    @Test fun duplicateKeysAccumulateInOrder() {
        val m = map("ticket\tটিকেট\nticket\tটিকিট\nticket\tটিকেট\n")
        assertEquals(listOf("টিকেট", "টিকিট"), m.lookup("ticket"))
    }

    @Test fun commentsBlanksAndMalformedSkipped() {
        val m = map(
            """
            # comment

            keyboard	কিবোর্ড
            noTabHere
            	leadingTabEmptyKey
            table
            """.trimIndent(),
        )
        assertEquals(1, m.size)
        assertEquals(listOf("কিবোর্ড"), m.lookup("keyboard"))
        assertFalse(m.contains("table"))
        assertFalse(m.contains("notabhere"))
    }

    @Test fun unmappedReturnsEmpty() {
        assertTrue(SpellingMap.EMPTY.lookup("anything").isEmpty())
        assertTrue(map("chair\tচেয়ার").lookup("mouse").isEmpty())
    }

    @Test fun severalAssetsMergeWithTheFirstLeading() {
        // How the app loads it: the curated loanword list, then the generated
        // romanized one. Both contribute, and a spelling in both keeps the
        // curated form in front.
        val m = SpellingMap.load(
            "keyboard\tকিবোর্ড\npic\tপিক\n".byteInputStream(Charsets.UTF_8),
            "tmr\tতোমার\npic\tছবি\n".byteInputStream(Charsets.UTF_8),
        )
        assertEquals(listOf("কিবোর্ড"), m.lookup("keyboard"))
        assertEquals(listOf("তোমার"), m.lookup("tmr"))
        assertEquals(listOf("পিক", "ছবি"), m.lookup("pic"))
    }

    @Test fun theHindiAssetsAreWellFormed() {
        for (name in listOf("en_hi.tsv", "hi_rom.tsv")) {
            val lines = java.io.File("src/main/assets/dictionaries/$name")
                .readLines()
                .filterNot { it.isBlank() || it.startsWith("#") }
            assertTrue("$name looks empty", lines.size > 100)
            for (line in lines) {
                val parts = line.split("\t")
                assertEquals("malformed line in $name: $line", 2, parts.size)
                assertTrue("non-ascii key in $name: $line", parts[0].all { it in 'a'..'z' })
                assertTrue("empty form in $name: $line", parts[1].isNotBlank())
                assertFalse(
                    "latin in hindi column of $name: $line",
                    parts[1].any { it in 'a'..'z' || it in 'A'..'Z' },
                )
                // Devanagari's nukta letters go the other way from Bengali's:
                // NFC *decomposes* them, the word lists carry the pair, and a
                // precomposed one here would never equal the dictionary's word.
                assertFalse("precomposed nukta in $name: $line", parts[1].any { it in 'क़'..'य़' })
            }
        }
        // Every shipped 4-language scheme's assets exist: a missing one is a crash
        // on the first keystroke of that layout, not a quiet fallback.
        val shippedIds = setOf("hi", "ta", "te")
        for (scheme in PhoneticSchemes.all.filter { it.languageId in shippedIds }) {
            for (asset in scheme.spellingAssets) {
                assertTrue("missing $asset", java.io.File("src/main/assets/$asset").isFile)
            }
        }
        assertEquals(
            setOf("bn", "hi", "ur", "mr", "gu", "pa", "or", "ta", "te", "kn", "ml", "ne", "as", "fa", "ar"),
            SpellingMap.LANGUAGES,
        )
    }

    @Test fun thePhoneticAssetsAreWellFormed() {
        for (scheme in PhoneticSchemes.all.filter { it.languageId in setOf("ta", "te") }) {
            val id = scheme.languageId
            for (asset in scheme.spellingAssets) {
                val lines = java.io.File("src/main/assets/$asset")
                    .readLines()
                    .filterNot { it.isBlank() || it.startsWith("#") }
                assertTrue("$asset looks empty", lines.size > 80)
                for (line in lines) {
                    val parts = line.split("\t")
                    assertEquals("malformed line in $asset: $line", 2, parts.size)
                    val (key, form) = parts
                    // Arabizi spells letters with digits and an apostrophe.
                    val keyOk = if (id == "ar") key.all { it in 'a'..'z' || it in '0'..'9' || it == '\'' } else key.all { it in 'a'..'z' }
                    assertTrue("bad key in $asset: $line", keyOk)
                    assertTrue("empty form in $asset: $line", form.isNotBlank())
                    assertFalse("latin in $asset: $line", form.any { it in 'a'..'z' || it in 'A'..'Z' })
                    // One word: a space would be committed as a phrase.
                    assertFalse("space in $asset: $line", form.contains(' '))
                    // Every letter the language's own: Urdu and Persian never
                    // write Arabic's ي ك, Arabic never Urdu's or Persian's ی ک ہ,
                    // and an Indic form stays in its script's block. Assamese
                    // writes ক'ত with the apostrophe the word list uses.
                    assertTrue("foreign letter in $asset: $line", form.all { scheme.isNative(it) || it in ALLOWED })
                    when (id) {
                        "ur", "fa" -> assertFalse("Arabic letter in $asset: $line", form.any { it == '\u064A' || it == '\u0643' })
                        "ar" -> assertFalse("Urdu/Persian letter in $asset: $line", form.any { it == '\u06CC' || it == '\u06A9' || it == '\u06C1' })
                    }
                }
            }
        }
    }

    private companion object {
        /** ZWNJ (Persian می‌), the apostrophe (Assamese ক'ত) and the hyphen (ৱাই-ফাই). */
        val ALLOWED = setOf('\u200C', '\'', '-')
    }
}
