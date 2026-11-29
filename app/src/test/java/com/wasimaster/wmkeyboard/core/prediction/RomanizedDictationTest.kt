package com.wasimaster.wmkeyboard.core.prediction

import com.wasimaster.wmkeyboard.core.script.RomanizedSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.FileNotFoundException

/** Dictation in a romanized language, heard as the language and written in Latin letters (#948). */
class RomanizedDictationTest {

    private val assets = mapOf(
        "dictionaries/en_ta.tsv" to "meeting\tமீட்டிங்\n",
        "dictionaries/ta_rom.tsv" to "romba\tரொம்ப\n",
    )

    private val dictation = RomanizedDictation { name ->
        assets[name]?.byteInputStream(Charsets.UTF_8) ?: throw FileNotFoundException(name)
    }

    @Test
    fun `trimmed romanized language variants are absent in 4-language build`() {
        assertNull(RomanizedSpeech.spokenAs("hi_rom"))
        assertNull(RomanizedSpeech.spokenAs("ta_rom"))
        assertNull(RomanizedSpeech.spokenAs("hi"))
        assertNull(RomanizedSpeech.spokenAs("en"))
        assertNull(RomanizedSpeech.spokenAs("kok_rom"))
        assertEquals(listOf("hi_rom", "en", "hi"), RomanizedSpeech.heard(listOf("hi_rom", "en", "hi")))
        assertEquals(emptyList<String>(), RomanizedSpeech.targets(listOf("hi_rom", "en")))
        assertEquals(emptyList<String>(), RomanizedSpeech.targets(listOf("hi_rom", "hi")))
    }

    @Test
    fun `native text is passed through unchanged when no romanized variant is active`() {
        dictation.prepare(listOf("hi", "ta", "te"))
        assertEquals("ரொம்ப நல்ல", dictation.romanize("ரொம்ப நல்ல", listOf("ta")))
        assertEquals(emptyMap<String, List<String>>(), dictation.unmapped("ரொம்ப நல்ல", listOf("ta")))
        assertEquals("meeting நல்ல", dictation.romanize("meeting நல்ல", listOf("ta")))
        assertEquals("नमस्ते", dictation.romanize("नमस्ते", listOf("hi")))
        assertEquals("ரொம்ப", dictation.romanize("ரொம்ப", emptyList()))
    }
}
