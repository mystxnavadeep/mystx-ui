package com.wasimaster.wmkeyboard.core.transliteration

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Varnam walk over the shipped tables: a spelling read through every
 * letter its patterns may stand for, kept only while a listed word starts
 * that way, answered by the list's commonest whole words.
 */
class VarnamSchemeTest {

    private val dir = File("../../app/src/main/assets/varnam")

    private fun scheme(lang: String) = File(dir, "$lang.tsv").inputStream().use(VarnamScheme::read)

    /** A word list in [String.compareTo] order, ranked by its counts. */
    private class Listed(counts: Map<String, Int>) : SortedWords {
        private val words = counts.keys.sorted()
        private val ranks = words.map { -counts.getValue(it).toLong() }
        override val size: Int get() = words.size
        override fun length(i: Int) = words[i].length
        override fun charAt(i: Int, at: Int) = words[i][at]
        override fun word(i: Int) = words[i]
        override fun rank(i: Int) = ranks[i]
    }

    // Common Telugu words to check the shipped table walk against.
    private val telugu = Listed(
        mapOf(
            "పాట" to 857, "పట" to 63, "మన" to 529, "కత" to 120,
            "పెళి" to 40, "ఒక" to 2459, "టెలుగు" to 107,
        ),
    )

    @Test fun everyShippedTableReads() {
        for (lang in VarnamSchemes.languages) {
            val s = scheme(lang)
            assertTrue(lang, s.tokenize("ka") != null)
        }
    }

    @Test fun theListDecidesBetweenTheLettersAPatternMayBe() {
        val te = scheme("te")
        assertEquals(listOf("పాట"), te.words("paata", telugu, 3))
        assertEquals(listOf("మన"), te.words("mana", telugu, 3))
        assertEquals(listOf("టెలుగు"), te.words("telugu", telugu, 3))

        // With two weighted readings for "ll" and "th", only listed words survive, ordered by rank.
        val weightedTsv = """
            a	1	അ		1	0	0	0
            e	1	എ	െ	1	0	0	0
            u	1	ഉ	ു	1	0	0	0
            m	3	മ്		1	0	0	0
            mm	3	മ്മ്		1	0	0	0
            ma	2	മ		1	0	0	0
            v	3	വ്		1	0	0	0
            ve	4	വെ		1	0	0	0
            ll	3	ല്ല്		1	0	200	0
            ll	3	ള്ള്		2	0	50	0
            lla	2	ല്ല		1	0	200	0
            lla	2	ള്ള		2	0	50	0
            th	3	ത്		1	0	200	0
            th	3	ത്ത്		2	0	50	0
            ra	2	ര		1	0	200	0
            pa	2	പ		1	0	200	0
            pa	4	പാ		2	0	50	0
            k	3	ക്		1	0	200	0
            ku	4	കു		1	0	200	0
            t	3	റ്റ്		1	0	200	0
            ti	4	റ്റി		2	0	50	0
        """.trimIndent().byteInputStream().use(VarnamScheme::read)
        val listed = Listed(mapOf("വെള്ളം" to 529, "വെള്ളി" to 40, "അമ്മ" to 857, "അമ്മാ" to 63))
        assertEquals("വെള്ളം", weightedTsv.words("vellam", listed, 3).first())
    }

    @Test fun nothingWhenTheListHasNoSuchWord() {
        val te = scheme("te")
        assertEquals(emptyList<String>(), te.words("keralam", telugu, 3))
        // A letter no pattern starts with stops the walk.
        assertEquals(emptyList<String>(), te.words("mana?", telugu, 3))
        assertEquals(emptyList<String>(), te.words("", telugu, 3))
    }

    @Test fun prefixesAreFoundInTheSortedList() {
        assertTrue(VarnamScheme.hasPrefix(telugu, "టెలు"))
        assertTrue(!VarnamScheme.hasPrefix(telugu, "టెలీ"))
    }
}
