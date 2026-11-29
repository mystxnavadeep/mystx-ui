package com.wasimaster.wmkeyboard.core.layout

import com.wasimaster.wmkeyboard.core.input.composer.Kana
import com.wasimaster.wmkeyboard.core.script.ComposerType
import com.wasimaster.wmkeyboard.core.script.LanguageRegistry
import com.wasimaster.wmkeyboard.core.script.ScriptId
import com.wasimaster.wmkeyboard.ime.keySpelling
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The guardrail the JSON asset layouts have instead of the compiler the Kotlin
 * [BuiltInLayouts] enjoy: every shipped `.wmlayout.json` under `assets/layouts`
 * must parse as a layout file, need **zero** repairs (a repair means the file is
 * wrong, not just old), be safe to enable, and name a language the registry
 * knows. A typo in one of these files would otherwise ship a broken keyboard for
 * that language and be caught only on a device.
 *
 * The files are read from disk rather than through an [android.content.res.AssetManager]
 * (which needs a device), the same way the emoji-catalog test reaches the
 * shipped catalog.
 */
class AssetLayoutsTest {

    private val layoutFiles: List<File> =
        File("src/main/assets/layouts")
            .listFiles { f -> f.name.endsWith(".${LayoutFile.FILE_EXTENSION}") }
            .orEmpty()
            .sortedBy { it.name }

    @Test
    fun `there are asset layouts to check`() {
        assertTrue("no asset layouts found under assets/layouts", layoutFiles.isNotEmpty())
    }

    @Test
    fun `every asset layout parses and needs no repair`() {
        for (file in layoutFiles) {
            val imported = LayoutFile.decode(file.readText())
            assertNotNull("${file.name} is not a valid layout file", imported)
            assertEquals(
                "${file.name} needed repairs: ${imported!!.repairNotes}",
                emptyList<LayoutMessage>(),
                imported.repairNotes,
            )
        }
    }

    @Test
    fun `every asset layout is safe to enable`() {
        for (file in layoutFiles) {
            val layout = LayoutFile.decode(file.readText())!!.layout
            assertTrue(
                "${file.name} (${layout.id}) cannot be enabled: " +
                    validateLayout(layout).filter { it.severity == LayoutSeverity.BLOCKING },
                layout.canBeEnabled(),
            )
        }
    }

    /**
     * Only the T9 keypads and the handwriting pads carry the field, so every other file gets the
     * default. Pinned because flipping that default would opt 1,259 layouts out of
     * the tablet grid in one edit, and nothing else would notice.
     */
    @Test
    fun `every asset layout opts in to tablet expansion`() {
        for (file in layoutFiles) {
            val layout = LayoutFile.decode(file.readText())!!.layout
            // The T9 keypads opt out, as builtin_t9 does: widening a keypad
            // with Tab, caps lock and a mirrored shift makes it neither.
            if (layout.layers.values.any { layer -> layer.rows.flatten().any { it.isAmbiguous() } }) continue
            // The handwriting pads opt out too (d9ebd3087): the letters page is
            // a drawing surface over one row of punctuation, not a key grid.
            if (layout.handwriting) continue
            assertTrue("${file.name} opted out of tablet expansion", layout.tabletExpand)
        }
    }

    @Test
    fun `every asset layout names a known language`() {
        for (file in layoutFiles) {
            val layout = LayoutFile.decode(file.readText())!!.layout
            assertTrue(
                "${file.name} has a blank langId",
                layout.langId.isNotBlank(),
            )
            assertTrue(
                "${file.name} names langId '${layout.langId}', which the registry does not know",
                LanguageRegistry.byId(layout.langId) !== LanguageRegistry.GENERIC,
            )
        }
    }

    @Test
    fun `the english flick layout reaches every letter from nine keys`() {
        // Issue #410: a MessagEase-style 3×3 board. The centre letters plus the
        // flick arms cover the alphabet; o carries all eight corners and edges.
        val file = layoutFiles.first { it.name == "en_flick.${LayoutFile.FILE_EXTENSION}" }
        val keys = LayoutFile.decode(file.readText())!!.layout
            .layers.values.flatMap { it.rows.flatten() }
        val o = keys.first { it.label == "o" }
        assertEquals(FlickDirection.entries.toSet(), o.flick.keys)
        assertEquals("q", o.flick[FlickDirection.UP_LEFT])
        val reachable = keys.filter { it.action == KeyAction.Text }
            .flatMap { listOf(it.output ?: it.label) + it.flick.values }
            .flatMap { it.toList() }
            .toSet()
        assertEquals(emptyList<Char>(), ('a'..'z').filterNot { it in reachable })
    }

    @Test
    fun `asset layout ids are unique and never shadow a built-in`() {
        val builtInIds = BuiltInLayouts.all.mapTo(HashSet()) { it.id }
        val seen = mutableSetOf<String>()
        for (file in layoutFiles) {
            val id = LayoutFile.decode(file.readText())!!.layout.id
            assertTrue("${file.name} reuses id '$id'", seen.add(id))
            assertTrue(
                "${file.name} id '$id' collides with a built-in layout",
                id !in builtInIds,
            )
        }
    }

}
