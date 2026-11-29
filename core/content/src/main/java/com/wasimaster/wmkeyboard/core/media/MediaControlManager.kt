package com.wasimaster.wmkeyboard.core.media

import android.content.Context
import android.graphics.Bitmap

data class MediaSnapshot(
    val title: String,
    val artist: String,
    val album: String,
    val packageName: String,
    val appLabel: String,
    val art: Bitmap?,
    val playing: Boolean,
    val positionMs: Long,
    val durationMs: Long,
    val positionUpdateTimeMs: Long,
    val speed: Float,
    val canNext: Boolean,
    val canPrev: Boolean,
    val canSeek: Boolean,
)

/**
 * Notification listener is removed in Mystx UPI Edition, so media session listener is disabled.
 */
@Suppress("UNUSED_PARAMETER")
class MediaControlManager(private val context: Context) {
    fun hasAccess(): Boolean = false
    fun start(onUpdate: (MediaSnapshot?) -> Unit) = onUpdate(null)
    fun peek(): MediaSnapshot? = null
    fun stop() = Unit
    fun playPause() = Unit
    fun next() = Unit
    fun previous() = Unit
    fun seekTo(positionMs: Long) = Unit
}

fun hasNotificationAccess(@Suppress("UNUSED_PARAMETER") context: Context): Boolean = false
