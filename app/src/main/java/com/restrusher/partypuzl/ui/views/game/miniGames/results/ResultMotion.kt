package com.restrusher.partypuzl.ui.views.game.miniGames.results

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import kotlin.math.PI
import kotlin.math.cos

/** The crown falls, overshoots, and settles at a jaunty −10° (`mr-crown`). */
internal fun Modifier.crownLanding(clock: SceneClock): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(1.0f, 0.5f))
    alpha = keyframes(p, 0f to 0f, 0.6f to 1f)
    translationY = keyframes(p, 0f to -150f, 0.6f to 8f, 0.8f to -5f, 1f to 0f) * density
    rotationZ = keyframes(p, 0f to -40f, 0.6f to -4f, 0.8f to -14f, 1f to -10f)
    transformOrigin = TransformOrigin(0.5f, 1f)
}

/**
 * Slides a player in from the side, overshoots and settles (`mr-left` / `mr-right`).
 * [fromLeft] picks the side.
 */
internal fun Modifier.slideInFromSide(clock: SceneClock, fromLeft: Boolean): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(0.45f, 0.6f))
    val side = if (fromLeft) -1f else 1f
    alpha = keyframes(p, 0f to 0f, 0.65f to 1f)
    translationX = keyframes(p, 0f to 220f, 0.65f to -12f, 1f to 0f) * side * density
    rotationZ = keyframes(p, 0f to 14f, 0.65f to -3f, 1f to 0f) * side
}

/** A gentle rocking loop of [period] seconds: ±7° and up to 7 dp up (`hp-wobble`). */
internal fun Modifier.wobble(period: Float = 1.5f, seconds: () -> Float): Modifier = graphicsLayer {
    val swing = (1f - cos(loopPhase(seconds(), period) * 2f * PI.toFloat())) / 2f
    rotationZ = -7f + 14f * swing
    translationY = -7f * swing * density
    transformOrigin = TransformOrigin(0.5f, 0.7f)
}

/** One turn every 6 s (`hp-spin`). */
internal fun Modifier.spin(seconds: () -> Float): Modifier = graphicsLayer {
    rotationZ = loopPhase(seconds(), 6f) * 360f
}
