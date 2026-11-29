package com.wasimaster.wmkeyboard.core.accessibility

import android.content.ComponentName
import android.content.Context
import android.graphics.Rect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Disabled in Mystx UPI Edition (no AccessibilityService is bundled or declared).
 */
object KeyboardPassthrough {
    private val _region = MutableStateFlow<Rect?>(null)
    val region: StateFlow<Rect?> = _region.asStateFlow()

    private val _serviceConnected = MutableStateFlow(false)
    val serviceConnected: StateFlow<Boolean> = _serviceConnected.asStateFlow()

    fun publishRegion(@Suppress("UNUSED_PARAMETER") rect: Rect?) = Unit
    fun setKeyboardShown(@Suppress("UNUSED_PARAMETER") shown: Boolean) = Unit
    internal fun setServiceConnected(@Suppress("UNUSED_PARAMETER") connected: Boolean) = Unit
    fun isServiceEnabled(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
}
