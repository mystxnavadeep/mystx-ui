package com.mystx.app

import android.content.Context
import com.mystx.app.manager.KeyManager
import com.mystx.app.manager.StatsManager

/**
 * Exposes shared Mystx process-wide managers from the Application instance so
 * Compose screens, process-text activities, and the IME keyboard service share
 * a single KeyManager (rate-limit benching and cursor) and StatsManager.
 */
interface MystxAppProvider {
    val keyManager: KeyManager
    val statsManager: StatsManager
    fun ensureMystxBridge() {}

    companion object {
        fun keyManager(context: Context): KeyManager =
            (context.applicationContext as? MystxAppProvider)?.keyManager
                ?: KeyManager(context.applicationContext)

        fun statsManager(context: Context): StatsManager =
            (context.applicationContext as? MystxAppProvider)?.statsManager
                ?: StatsManager(context.applicationContext)
    }
}
