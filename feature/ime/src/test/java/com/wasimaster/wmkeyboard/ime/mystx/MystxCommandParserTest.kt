package com.wasimaster.wmkeyboard.ime.mystx

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MystxCommandParserTest {

    private val defaultTriggers = listOf(
        "?fix",
        "?improve",
        "?shorten",
        "?formal",
        "?casual",
        "?reply",
        "?undo",
        "?explain",
    )

    @Test
    fun `partial trigger matches trailing slash and question prefix`() {
        val slash = MystxCommandParser.extractPartialTrigger("hello world /fi", configuredPrefix = "?")
        assertNotNull(slash)
        assertEquals(12, slash?.startOffset)
        assertEquals(15, slash?.endOffset)
        assertEquals('/', slash?.prefix)
        assertEquals("fi", slash?.query)

        val qMark = MystxCommandParser.extractPartialTrigger("?", configuredPrefix = "?")
        assertNotNull(qMark)
        assertEquals(0, qMark?.startOffset)
        assertEquals(1, qMark?.endOffset)
        assertEquals("", qMark?.query)
    }

    @Test
    fun `password field never exposes triggers or suggestions`() {
        assertNull(
            MystxCommandParser.extractPartialTrigger(
                beforeCursor = "secret ?fix",
                configuredPrefix = "?",
                isPasswordField = true,
            )
        )
        assertNull(
            MystxCommandParser.matchCompleteTrigger(
                beforeCursor = "secret /explain",
                configuredPrefix = "?",
                enabledTriggers = defaultTriggers,
                isPasswordField = true,
            )
        )
    }

    @Test
    fun `urls paths and doubled punctuation do not false trigger`() {
        assertNull(MystxCommandParser.extractPartialTrigger("https://example.com/fix", "?"))
        assertNull(MystxCommandParser.extractPartialTrigger("Why?", "?"))
        assertNull(MystxCommandParser.extractPartialTrigger("hello ??", "?"))
        assertNull(MystxCommandParser.extractPartialTrigger("path /usr/bin", "?"))
        assertNull(MystxCommandParser.extractPartialTrigger("What? ", "?"))
    }

    @Test
    fun `complete trigger matches explain and translate language code`() {
        val explain = MystxCommandParser.matchCompleteTrigger(
            beforeCursor = "Kotlin coroutines /explain",
            configuredPrefix = "?",
            enabledTriggers = defaultTriggers,
        )
        assertNotNull(explain)
        assertTrue(explain!!.isExplain)
        assertEquals("Kotlin coroutines", explain.queryText)
        assertEquals(18, explain.startOffsetInBeforeCursor)

        val translate = MystxCommandParser.matchCompleteTrigger(
            beforeCursor = "Good morning ?translate:te",
            configuredPrefix = "?",
            enabledTriggers = defaultTriggers,
        )
        assertNotNull(translate)
        assertFalse(translate!!.isExplain)
        assertEquals("te", translate.explicitTargetLanguage)
        assertEquals("Good morning", translate.queryText)
        assertEquals(13, translate.startOffsetInBeforeCursor)
    }

    @Test
    fun `complete trigger defers when longer trigger shares prefix`() {
        val triggersWithAmbiguity = defaultTriggers + "?fixit"
        val deferMatch = MystxCommandParser.matchCompleteTrigger(
            beforeCursor = "hello /fix",
            configuredPrefix = "?",
            enabledTriggers = triggersWithAmbiguity,
            requireUnambiguous = true,
        )
        assertNull(deferMatch)

        val explicitTapMatch = MystxCommandParser.matchCompleteTrigger(
            beforeCursor = "hello /fix",
            configuredPrefix = "?",
            enabledTriggers = triggersWithAmbiguity,
            requireUnambiguous = false,
        )
        assertNotNull(explicitTapMatch)
        assertEquals("/fix", explicitTapMatch?.trigger)
    }
}
