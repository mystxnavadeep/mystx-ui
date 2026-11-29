package com.wasimaster.wmkeyboard.core.accessibility

import android.content.Context
import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class TouchMouseService {
    companion object {
        const val SEGMENT_MS = 16L

        @Volatile
        var current: TouchMouse? = null
            internal set

        @get:ChecksSdkIntAtLeast(api = Build.VERSION_CODES.O)
        val canContinue: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

        fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    }
}

class TouchMouse {
    fun reset() = Unit

    fun tap(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
        @Suppress("UNUSED_PARAMETER") times: Int = 1,
    ): Boolean = false

    fun longPress(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
        @Suppress("UNUSED_PARAMETER") holdFirstMs: Long = 0L,
    ): Boolean = false

    fun pressDown(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
        @Suppress("UNUSED_PARAMETER") holdMs: Long = 0L,
    ): Boolean = false

    fun continueTo(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
        @Suppress("UNUSED_PARAMETER") durationMs: Long = 16L,
        @Suppress("UNUSED_PARAMETER") last: Boolean = false,
    ): Boolean = false

    fun swipe(
        @Suppress("UNUSED_PARAMETER") fromX: Float,
        @Suppress("UNUSED_PARAMETER") fromY: Float,
        @Suppress("UNUSED_PARAMETER") toX: Float,
        @Suppress("UNUSED_PARAMETER") toY: Float,
        @Suppress("UNUSED_PARAMETER") durationMs: Long = 200L,
        @Suppress("UNUSED_PARAMETER") holdFirstMs: Long = 0L,
    ): Boolean = false

    fun startHold(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
    ): Boolean = false

    fun moveHold(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
    ): Boolean = false

    fun endHold(
        @Suppress("UNUSED_PARAMETER") x: Float,
        @Suppress("UNUSED_PARAMETER") y: Float,
    ): Boolean = false
}
