package com.wasimaster.wmkeyboard.app

/**
 * Play-Protect & UPI-safe feature gates for Mystx UPI Edition.
 * All Accessibility, Overlay, NotificationListener, Storage, Contacts,
 * and external SupportKori links are permanently disabled.
 */
object ChannelFeatures {
    private fun disabled(): Boolean = false

    val SCREENSHOT_CLIPS: Boolean get() = disabled()
    val GESTURE_PASSTHROUGH: Boolean get() = disabled()
    val SCREEN_CONTEXT: Boolean get() = disabled()
    val SPLIT_SCREEN_HELPER: Boolean get() = disabled()
    val SYSTEM_BUTTONS: Boolean get() = disabled()
    val TOUCH_MOUSE: Boolean get() = disabled()
    val CLOCK_RING_SERVICE: Boolean get() = disabled()
    val CLOCK_FULL_SCREEN: Boolean get() = disabled()
    val GALLERY_BROWSER: Boolean get() = disabled()
    val FILE_MANAGER: Boolean get() = disabled()
    val SUPPORTKORI_LINK: Boolean get() = disabled()
}
