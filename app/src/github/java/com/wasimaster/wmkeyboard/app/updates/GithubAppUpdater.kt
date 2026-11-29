package com.wasimaster.wmkeyboard.app.updates

import androidx.compose.runtime.Composable

/**
 * Self-updater is disabled in Mystx UPI Edition (Play-Protect safe).
 */
@Composable
internal fun rememberAppUpdater(): AppUpdater = NoAppUpdater
