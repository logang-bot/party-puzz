package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.cos
import kotlin.math.sin

/** A window of a [SceneClock]: [start] and [duration] in seconds. */
internal data class SceneBeat(val start: Float, val duration: Float)

/** Slams in from twice its size with a small overshoot (the design's `hp-slam`). */
internal fun Modifier.slamIn(clock: SceneClock, beat: SceneBeat): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(beat.start, beat.duration))
    val scale = keyframes(p, 0f to 2f, 0.5f to 0.95f, 0.75f to 1.03f, 1f to 1f)
    scaleX = scale
    scaleY = scale
    alpha = keyframes(p, 0f to 0f, 0.5f to 1f)
}

/** Pops up from a third of its size with an overshoot (`hp-pop`). */
internal fun Modifier.popIn(clock: SceneClock, beat: SceneBeat, origin: TransformOrigin = TransformOrigin.Center): Modifier =
    graphicsLayer {
        val p = easeOut(clock.progress(beat.start, beat.duration))
        val scale = keyframes(p, 0f to 0.3f, 0.6f to 1.15f, 1f to 1f)
        scaleX = scale
        scaleY = scale
        alpha = keyframes(p, 0f to 0f, 0.6f to 1f)
        transformOrigin = origin
    }

/** Grows in from a fifth of its size (`hp-glowin`). */
internal fun Modifier.glowIn(clock: SceneClock, beat: SceneBeat): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(beat.start, beat.duration))
    val scale = keyframes(p, 0f to 0.2f, 0.4f to 1.15f, 1f to 1f)
    scaleX = scale
    scaleY = scale
    alpha = keyframes(p, 0f to 0f, 0.4f to 1f)
}

/** Fades in while rising 14 dp (`hp-up`). */
internal fun Modifier.riseIn(clock: SceneClock, start: Float): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(start, 0.4f))
    alpha = p
    translationY = (1f - p) * 14f * density
}

/** Falls in from above, bounces and settles (`hp-drop`). */
internal fun Modifier.dropIn(clock: SceneClock, beat: SceneBeat): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(beat.start, beat.duration))
    translationY = keyframes(p, 0f to -360f, 0.55f to 18f, 0.75f to -9f, 1f to 0f) * density
    rotationZ = keyframes(p, 0f to -16f, 0.55f to 3f, 0.75f to -1f, 1f to 0f)
    alpha = keyframes(p, 0f to 0f, 0.55f to 1f)
}

/**
 * A decaying camera shake (`hp-cam`): x = sin(14·7.1·p)·16·(1−p) dp, y = cos(14·5.3·p)·13·(1−p) dp,
 * a tilt of up to 1.6° and a 5% zoom, all fading to rest as p reaches 1.
 */
internal fun Modifier.cameraShake(clock: SceneClock, beat: SceneBeat): Modifier = graphicsLayer {
    val p = clock.progress(beat.start, beat.duration)
    val decay = if (p <= 0f) 0f else 1f - p
    translationX = sin(p * 14f * 7.1f) * 16f * decay * density
    translationY = cos(p * 14f * 5.3f) * 13f * decay * density
    rotationZ = sin(p * 14f * 3.7f) * 1.6f * decay
    scaleX = 1f + 0.05f * decay
    scaleY = 1f + 0.05f * decay
}
