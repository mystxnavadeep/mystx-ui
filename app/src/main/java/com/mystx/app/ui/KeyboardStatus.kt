package com.mystx.app.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager

/**
 * Keyboard-only activation helpers replacing Accessibility/Battery checks for
 * Mystx UPI Edition. Reads only standard Android InputMethodManager /
 * Settings.Secure APIs and launches system IME settings or the WM Keyboard settings UI.
 */
object KeyboardStatus {

    fun isMystxKeyboardEnabled(context: Context): Boolean {
        return try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                ?: return false
            imm.enabledInputMethodList.any { it.packageName == context.packageName }
        } catch (_: Exception) {
            false
        }
    }

    fun isMystxKeyboardSelected(context: Context): Boolean {
        return try {
            val current = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.DEFAULT_INPUT_METHOD
            )
            current?.startsWith("${context.packageName}/") == true
        } catch (_: Exception) {
            false
        }
    }

    fun openEnableKeyboardSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        } catch (_: Exception) {
        }
    }

    fun showKeyboardPicker(context: Context) {
        try {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showInputMethodPicker()
        } catch (_: Exception) {
        }
    }

    fun openKeyboardSettings(context: Context) {
        try {
            val intent = Intent(
                context,
                com.wasimaster.wmkeyboard.app.MainActivity::class.java
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
        } catch (_: Exception) {
        }
    }
}
