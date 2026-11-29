package com.wasimaster.wmkeyboard.core.accessibility

import android.content.Context
import android.os.Build
import com.wasimaster.wmkeyboard.core.settings.SystemButton

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class SystemButtonsService {
    companion object {
        @Volatile
        var current: SystemButtons? = null
            internal set

        val supported: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

        fun isEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    }
}

class SystemButtons {
    fun takeScreenshot(): Boolean = false
    fun press(@Suppress("UNUSED_PARAMETER") button: SystemButton): Boolean = false
}
