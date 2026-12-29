package com.jorgonzalez.yopa

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * The game's sound effects. One player for the whole app, loaded at start-up, so a sound
 * that plays as the game screen closes (the round-end fanfare) is not cut off.
 */
object GameSounds {
    private var pool: SoundPool? = null
    private var success = 0
    private var fanfare = 0

    fun init(context: Context) {
        if (pool != null) return
        val player = SoundPool.Builder()
            .setMaxStreams(2)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .build()
        success = player.load(context, R.raw.sfx_success, 1)
        fanfare = player.load(context, R.raw.sfx_fanfare, 1)
        pool = player
    }

    /** A "ta-da" after a correct answer. */
    fun playSuccess() {
        pool?.play(success, 1f, 1f, 1, 0, 1f)
    }

    /** The fanfare when a round is completed. */
    fun playFanfare() {
        pool?.play(fanfare, 1f, 1f, 1, 0, 1f)
    }
}
