package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.media.AudioManager
import android.media.ToneGenerator

/** The sound each tile makes. */
internal interface SimonTones {
    fun play(tile: Int, durationMs: Int)
    fun release()
}

private const val VOLUME = 70

/** Keypad tones that rise in pitch from the first tile to the last. */
private val TileTones = listOf(
    ToneGenerator.TONE_DTMF_1,
    ToneGenerator.TONE_DTMF_5,
    ToneGenerator.TONE_DTMF_9,
    ToneGenerator.TONE_DTMF_D
)

/** Plays the tones at the media volume. The game goes on in silence if the system has no generator to spare. */
internal class SimonTonePlayer : SimonTones {

    private val generator: ToneGenerator? =
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, VOLUME) }.getOrNull()

    override fun play(tile: Int, durationMs: Int) {
        generator?.startTone(TileTones[tile], durationMs)
    }

    override fun release() {
        generator?.release()
    }
}
