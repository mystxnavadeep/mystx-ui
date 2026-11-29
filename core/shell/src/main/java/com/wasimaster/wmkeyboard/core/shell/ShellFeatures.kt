package com.wasimaster.wmkeyboard.core.shell

import android.content.Context

/**
 * Disabled in Mystx UPI Edition (no Shizuku or root shell features).
 */
@Suppress("UNUSED_PARAMETER")
object ShellFeatures {
    private fun shellDisabled(): Boolean = false

    val offered: Boolean get() = shellDisabled()

    fun isEnabled(context: Context): Boolean = false
    fun setEnabled(context: Context, on: Boolean) = Unit
    fun replyReadsScreen(context: Context): Boolean = false
    fun replyReadsScreenSetting(context: Context): Boolean = false
    fun setReplyReadsScreen(context: Context, on: Boolean) = Unit
    fun capturesScreen(context: Context): Boolean = false
    fun capturesScreenSetting(context: Context): Boolean = false
    fun setCapturesScreen(context: Context, on: Boolean) = Unit
}

@Suppress("UNUSED_PARAMETER")
object ShellGrants {
    data class GrantOutcome(val granted: Int, val asked: Int)

    suspend fun makeDefaultKeyboard(context: Context, imeService: String): Boolean? = null
    fun missingRuntimePermissions(context: Context): List<String> = emptyList()
    suspend fun grantRuntimePermissions(context: Context): GrantOutcome? = null
    fun canWriteSecureSettings(context: Context): Boolean = false
    suspend fun grantWriteSecureSettings(context: Context): Boolean? = null
    suspend fun allowNotificationListener(context: Context, listenerService: String): Boolean? = null
    fun readsSensitiveNotifications(context: Context): Boolean = false
    suspend fun allowSensitiveNotifications(context: Context, listenerService: String): Boolean? = null
    suspend fun enableAccessibilityService(context: Context, service: String): Boolean? = null
    suspend fun useSpellChecker(context: Context, spellService: String): Boolean? = null
    fun isSpellChecker(context: Context, spellService: String): Boolean = false
}
