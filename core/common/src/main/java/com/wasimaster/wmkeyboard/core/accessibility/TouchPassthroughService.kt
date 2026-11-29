package com.wasimaster.wmkeyboard.core.accessibility

import android.content.Context

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class TouchPassthroughService {
    companion object {
        fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    }
}
