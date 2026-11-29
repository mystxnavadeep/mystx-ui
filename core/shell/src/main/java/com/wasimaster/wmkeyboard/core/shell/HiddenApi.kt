package com.wasimaster.wmkeyboard.core.shell

/**
 * Hidden-API exemption stub for Mystx UPI Edition (no hiddenapibypass or shell privilege hooks).
 */
object HiddenApi {
    /** Always false in keyboard-only UPI-safe builds. */
    fun exempt(): Boolean = false
}
