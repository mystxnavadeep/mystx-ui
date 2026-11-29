package com.wasimaster.wmkeyboard.app

import org.junit.Assert.assertEquals
import org.junit.Test

/** The language a `.wmlm` file's name seeds the import dialog with. */
class LanguageModelImportTest {

    @Test
    fun `the language a model is named after is the guess`() {
        assertEquals("hi", WMFileTypes.languageGuessFromName("hi_context.wmlm"))
        assertEquals("hi", WMFileTypes.languageGuessFromName("HI-context.wmlm"))
        assertEquals("ta", WMFileTypes.languageGuessFromName("ta_context.wmlm"))
        assertEquals("te", WMFileTypes.languageGuessFromName("TE-model.wmlm"))
    }

    @Test
    fun `a name that names no language seeds English`() {
        assertEquals("en", WMFileTypes.languageGuessFromName("context.wmlm"))
        assertEquals("en", WMFileTypes.languageGuessFromName("trained model.wmlm"))
        assertEquals("en", WMFileTypes.languageGuessFromName(".wmlm"))
    }
}
