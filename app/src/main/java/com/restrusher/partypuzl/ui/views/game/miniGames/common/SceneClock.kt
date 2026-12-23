package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.withContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.math.pow

/**
 * Seconds since a scripted scene started. Every element reads its own window of it, which is how
 * the design's CSS timelines (`--st` start, `--du` duration) port across one-to-one.
 */
@Stable
class SceneClock internal constructor(private val time: State<Float>) {
    val seconds: Float get() = time.value

    /** How far through the window that opens at [start] and lasts [duration] seconds, 0..1. */
    fun progress(start: Float, duration: Float): Float =
        ((seconds - start) / duration).coerceIn(0f, 1f)

    /** This clock as a scene that starts [delay] seconds later sees it. */
    fun delayedBy(delay: Float): SceneClock = SceneClock(derivedStateOf { time.value - delay })
}

/**
 * A clock that runs from 0 to [totalSeconds] once. [frozen], or a preview, parks it on the last
 * frame. [fullSpeed] keeps it running with reduce motion on, for scripts that are only fades then.
 */
@Composable
internal fun rememberSceneClock(totalSeconds: Float, frozen: Boolean = false, fullSpeed: Boolean = false): SceneClock {
    val parked = frozen || LocalInspectionMode.current
    val time = remember { Animatable(if (parked) totalSeconds else 0f) }
    LaunchedEffect(parked) {
        if (parked) time.snapTo(totalSeconds)
        else withContext(if (fullSpeed) FullSpeedMotion else EmptyCoroutineContext) {
            time.animateTo(totalSeconds, tween((totalSeconds * 1000).toInt(), easing = LinearEasing))
        }
    }
    return remember { SceneClock(time.asState()) }
}

/** The CSS `ease-out` the design's timelines default to, as a cubic. */
internal fun easeOut(progress: Float): Float = 1f - (1f - progress).pow(3)

/**
 * Piecewise-linear interpolation through `position to value` [stops], like a CSS keyframe list.
 * Before the first stop it holds the first value, after the last it holds the last.
 */
internal fun keyframes(progress: Float, vararg stops: Pair<Float, Float>): Float {
    val next = stops.indexOfFirst { it.first >= progress }
    if (next <= 0) return if (next == 0) stops.first().second else stops.last().second
    val (p0, v0) = stops[next - 1]
    val (p1, v1) = stops[next]
    return v0 + (v1 - v0) * ((progress - p0) / (p1 - p0))
}
