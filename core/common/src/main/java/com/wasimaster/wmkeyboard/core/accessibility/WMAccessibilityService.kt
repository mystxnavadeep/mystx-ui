package com.wasimaster.wmkeyboard.core.accessibility

import android.content.ComponentName
import android.content.Context

/** No-op placeholder in Mystx UPI Edition (no AccessibilityService exists). */
class WMAccessibilityService

object AccessibilityEntries {
    fun isMerged(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
    fun activeComponent(context: Context, service: Class<*>): ComponentName =
        ComponentName(context, service)
    fun isOn(@Suppress("UNUSED_PARAMETER") context: Context, @Suppress("UNUSED_PARAMETER") service: Class<*>): Boolean = false
    fun setMerged(@Suppress("UNUSED_PARAMETER") context: Context, @Suppress("UNUSED_PARAMETER") merged: Boolean): Boolean = false
}
