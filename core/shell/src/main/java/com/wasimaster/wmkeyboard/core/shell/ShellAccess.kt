package com.wasimaster.wmkeyboard.core.shell

import android.content.Context
import android.view.KeyEvent
import android.view.MotionEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One shell command's result: [code] is the exit status, -1 on timeout. */
data class ShellResult(val code: Int, val output: String) {
    val ok: Boolean get() = code == 0
}

/** Which identity commands run under right now. */
enum class ShellKind { NONE, SHIZUKU, ROOT }

/**
 * Disabled in Mystx UPI Edition (no Shizuku, no su/root shell execution).
 */
@Suppress("UNUSED_PARAMETER")
object ShellAccess {

    @Volatile
    var rootAllowed: Boolean = false

    private val _granted = MutableStateFlow(false)
    val shizukuGranted: StateFlow<Boolean> = _granted.asStateFlow()

    enum class Request {
        ASKED,
        UNAVAILABLE,
        DENIED_FOR_GOOD,
    }

    fun init(context: Context? = null) = Unit
    fun refresh() = Unit
    fun shizukuRunning(): Boolean = false
    fun shizukuInstalled(context: Context): Boolean = false
    fun requestShizuku(): Request = Request.UNAVAILABLE
    val suPresent: Boolean get() = false
    fun kind(): ShellKind = ShellKind.NONE
    val available: Boolean get() = false

    suspend fun exec(context: Context, command: String): ShellResult? = null
    suspend fun execBytes(context: Context, command: String, maxBytes: Int = 64 * 1024 * 1024): ByteArray? = null
    suspend fun injectMotion(context: Context, event: MotionEvent, displayId: Int): Boolean = false
    suspend fun injectKey(context: Context, event: KeyEvent, displayId: Int): Boolean = false
    fun injectMotionNow(event: MotionEvent, displayId: Int): Boolean = false
    fun injectKeyNow(event: KeyEvent, displayId: Int): Boolean = false
    fun injectMouseNow(
        action: Int,
        x: Float,
        y: Float,
        buttons: Int,
        actionButton: Int = 0,
        hScroll: Float = 0f,
        vScroll: Float = 0f,
        downTime: Long = 0L,
        displayId: Int = 0,
    ): Boolean = false

    val connected: Boolean get() = false
    suspend fun connect(context: Context): Boolean = false
    val canInject: Boolean get() = false
}
