package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.ShapeDot
import com.restrusher.partypuzl.ui.theme.ShapeMistake
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import kotlin.math.abs

private const val INK_WIDTH = 11f
private const val RIPPLE_SECONDS = 1.8f

private val rippleOffsets = listOf(0f, 1.2f)
private val sparkFlights = listOf(Offset(-20f, -26f), Offset(18f, -30f), Offset(28f, -8f), Offset(-28f, 6f), Offset(4f, 30f))

/** [points] as a path, closed for a finished outline. */
internal fun linePath(points: List<Offset>, closed: Boolean = false): Path = Path().apply {
    points.forEachIndexed { i, p -> if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y) }
    if (closed) close()
}

/** The line: a wide glow, the player's gradient, and a thin shine down the middle. */
internal fun DrawScope.drawInk(line: Path, tint: PlayerTint) {
    val gradient = Brush.linearGradient(listOf(tint.primary, tint.secondary), Offset(-128f, -128f), Offset(132f, 132f))
    drawPath(line, tint.primary.copy(alpha = 0.28f), style = roundStroke(24f))
    drawPath(line, gradient, style = roundStroke(INK_WIDTH))
    drawPath(line, Color.White.copy(alpha = 0.45f), style = roundStroke(3f))
}

/** The glowing tip under the finger, throwing off sparks. */
internal fun DrawScope.drawSpark(tip: Offset, tint: PlayerTint, seconds: Float) {
    val flicker = 1f - abs(loopPhase(seconds, 0.44f) * 2f - 1f)
    drawCircle(tint.primary.copy(alpha = 0.28f + 0.07f * flicker), 24f * (0.78f + 0.52f * flicker), tip)
    drawCircle(Color.White, 11f, tip)
    sparkFlights.forEachIndexed { i, flight ->
        val phase = loopPhase(seconds, period = 0.45f + i * 0.07f, offset = i * 0.13f)
        val alpha = keyframes(phase, 0f to 0f, 0.15f to 1f, 1f to 0f)
        drawCircle(Color.White.copy(alpha = alpha), 2.4f * (1f - 0.75f * phase), tip + flight * phase)
    }
}

internal fun DrawScope.drawDot(alpha: Float) {
    val glow = Brush.radialGradient(listOf(ShapeDot.copy(alpha = 0.6f), Color.Transparent), Offset.Zero, 28f)
    drawCircle(glow, 28f, Offset.Zero, alpha)
    drawCircle(ShapeDot, 16f, Offset.Zero, 0.25f * alpha)
    drawCircle(ShapeDot, 8f, Offset.Zero, alpha)
}

/** Two ripples leaving the dot, while it waits for a finger. */
internal fun DrawScope.drawDotRipples(seconds: Float) = rippleOffsets.forEach { offset ->
    val phase = loopPhase(seconds, RIPPLE_SECONDS, offset)
    val alpha = keyframes(phase, 0f to 0f, 0.08f to 1f, 0.42f to 0f)
    val growth = keyframes(phase, 0f to 0.3f, 0.42f to 1.05f)
    drawCircle(Color.White.copy(alpha = 0.75f * alpha), 22f * growth, Offset.Zero, style = Stroke(2f))
}

/** The perfect shape as a dashed line over the drawing, with the parts that strayed from it in red. */
internal fun DrawScope.drawCorrections(score: ShapeScore, fit: Path, alpha: Float) {
    score.drawn.zipWithNext().forEachIndexed { i, (from, to) ->
        val strayed = strayAlpha(score.gaps[i + 1]) * alpha
        if (strayed > 0f) drawLine(ShapeMistake, from, to, INK_WIDTH, StrokeCap.Round, alpha = strayed)
    }
    val dashes = PathEffect.dashPathEffect(floatArrayOf(3f, 9f))
    drawPath(fit, Color.White, alpha, Stroke(3f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dashes))
}

/** How red a gap turns a part of the line: nothing up to 5% of the drawing's size, all of it from 14%. */
private fun strayAlpha(gap: Float): Float =
    ((gap - 0.05f) / 0.09f).coerceIn(0f, 1f).let { if (it > 0.05f) it else 0f }

private fun roundStroke(width: Float) = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round)
