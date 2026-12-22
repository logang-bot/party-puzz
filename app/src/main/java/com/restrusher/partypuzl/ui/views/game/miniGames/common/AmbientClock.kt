package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Seconds since the caller entered composition, ticking every frame, for looping decoration
 * (confetti, spinning rings, throbbing glows). Stays at 0 when [running] is false.
 */
@Composable
internal fun rememberAmbientSeconds(running: Boolean = true): State<Float> {
    val seconds = remember { mutableFloatStateOf(0f) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val start = withFrameNanos { it }
        while (true) withFrameNanos { seconds.floatValue = (it - start) / 1_000_000_000f }
    }
    return seconds
}

/** Where a loop of [period] seconds is at [seconds], 0..1, starting [offset] seconds in. */
internal fun loopPhase(seconds: Float, period: Float, offset: Float = 0f): Float =
    ((seconds + offset) / period).mod(1f)
