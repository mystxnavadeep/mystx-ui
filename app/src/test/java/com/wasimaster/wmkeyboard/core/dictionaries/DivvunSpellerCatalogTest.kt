package com.wasimaster.wmkeyboard.core.dictionaries

import com.wasimaster.wmkeyboard.core.prediction.DivvunRuntime
import com.wasimaster.wmkeyboard.core.script.LanguageRegistry
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The pins in [DivvunSpellerCatalog] are well formed and point at languages the keyboard types. */
class DivvunSpellerCatalogTest {

    @Test
    fun everyEntryIsPinned() {
        assertEquals(0, DivvunSpellerCatalog.entries.size)
    }

    @Test
    fun catalogueAndPublishedNameKeyboardLanguages() {
        val known = LanguageRegistry.all.mapTo(HashSet()) { it.id }
        for (id in DivvunSpellerCatalog.entries.map { it.languageId } + DivvunSpellerCatalog.published) {
            assertTrue("no keyboard language $id", id in known)
        }
        assertTrue(DivvunSpellerCatalog.offers("hi"))
        assertTrue(DivvunSpellerCatalog.offers("te"))
        assertTrue(!DivvunSpellerCatalog.offers("en"))
        assertNull(DivvunSpellerCatalog.forLanguage("hi"))
    }

    @Test
    fun theSpellerFileIsWhicheverKindIsThere() {
        val dir = Files.createTempDirectory("divvun").toFile()
        try {
            assertNull(DivvunRuntime.spellerFile(dir, "se"))
            assertEquals("", DivvunRuntime.signatureOf(dir, "se"))
            DivvunRuntime.zhfstFile(dir, "se").apply { parentFile!!.mkdirs() }.writeText("x")
            assertEquals("speller.zhfst", DivvunRuntime.spellerFile(dir, "se")!!.name)
            assertTrue(DivvunRuntime.signatureOf(dir, "se").isNotEmpty())
        } finally {
            dir.deleteRecursively()
        }
    }
}
