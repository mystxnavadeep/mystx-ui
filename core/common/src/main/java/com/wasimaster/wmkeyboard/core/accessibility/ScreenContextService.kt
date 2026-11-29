package com.wasimaster.wmkeyboard.core.accessibility

import android.content.Context

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class ScreenContextService {
    data class Screen(val packageName: String, val text: String)

    class Tap(
        val packageName: String,
        val text: String,
        val offset: Int,
        val rects: IntArray?,
        val rectsFrom: Int,
        val bounds: IntArray,
    )

    companion object {
        const val MAX_CHARS = 12_000

        @Volatile
        var current: ScreenReader? = null
            internal set

        fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    }
}

class ScreenReader {
    fun read(): ScreenContextService.Screen? = null
    fun textAt(
        @Suppress("UNUSED_PARAMETER") x: Int,
        @Suppress("UNUSED_PARAMETER") y: Int,
    ): ScreenContextService.Tap? = null
}
