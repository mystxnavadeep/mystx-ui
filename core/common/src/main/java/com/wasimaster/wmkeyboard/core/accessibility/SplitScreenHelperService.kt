package com.wasimaster.wmkeyboard.core.accessibility

import android.content.Context
import android.graphics.Rect

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class SplitScreenHelperService {
    companion object {
        @Volatile
        var current: SplitScreenHelper? = null
            internal set

        fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    }
}

class SplitScreenHelper {
    fun inSplit(): Boolean = false
    fun toggleSplit(): Boolean = false
    fun toggleSplitListed(): Boolean = false
    fun enterSplit(): Boolean = false
    fun freeSplitBounds(): Rect? = null
    suspend fun awaitWindowOf(
        @Suppress("UNUSED_PARAMETER") packageName: String,
        @Suppress("UNUSED_PARAMETER") timeoutMs: Long = 2_000L,
    ): Boolean = false
}
