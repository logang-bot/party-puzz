package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

private const val SAMPLES = 80
private const val STRICTNESS = 5f
private const val MIN_LINE_LENGTH = 200f

private val forgivenTilts = -12..12 step 3
private val evenWeights = List(SAMPLES) { 1f }

/** A drawn line starts and ends in the same place, so its two ends share one point's weight. */
private val drawnWeights = List(SAMPLES) { if (it == 0 || it == SAMPLES - 1) 0.5f else 1f }

/**
 * How close a drawing came. [drawn] is the line in evenly spaced points, [fit] the perfect shape
 * laid over it, and [gaps] how far each drawn point is from it, as a share of the drawing's size.
 */
data class ShapeScore(val percent: Int, val drawn: List<Offset>, val fit: List<Offset>, val gaps: List<Float>)

/** Why a line doesn't count and is drawn again. */
enum class InkProblem { TOO_SMALL, MISSED_DOT }

enum class ShapeVerdict(val minPercent: Int) { FLAWLESS(95), SHARP(86), GOOD(74), WOBBLY(55), LOST(0) }

/** Where a line sits, and its size as the root mean square distance from its centre. */
private data class Frame(val centre: Offset, val radius: Float)

private data class Fit(val outline: List<Offset>, val gaps: List<Float>, val error: Float)

/**
 * Lays the perfect shape over the drawing with the same centre and size, tilted up to 12° to match,
 * and measures the average gap between the two lines both ways, as a share of the size:
 * percent = 100 · e^(−5 · gap). Size, direction and a small tilt cost nothing.
 */
internal fun scoreShape(ink: List<Offset>, shape: MiniGameShape): ShapeScore {
    val drawn = resample(ink, SAMPLES, closed = false)
    val frame = frameOf(drawn, drawnWeights)
    val outline = unitOutline(shape)
    val best = forgivenTilts.map { fit(drawn, frame, outline.placed(frame, it)) }.minBy { it.error }
    return ShapeScore((100f * exp(-STRICTNESS * best.error)).roundToInt(), drawn, best.outline, best.gaps)
}

/** What is wrong with a line drawn around the dot at (0, 0), or null when it counts. */
internal fun inkProblem(ink: List<Offset>): InkProblem? = when {
    lineLength(ink) < MIN_LINE_LENGTH -> InkProblem.TOO_SMALL
    !encloses(ink, Offset.Zero) -> InkProblem.MISSED_DOT
    else -> null
}

internal fun shapeVerdict(percent: Int): ShapeVerdict = ShapeVerdict.entries.first { percent >= it.minPercent }

private fun frameOf(points: List<Offset>, weights: List<Float>): Frame {
    val total = weights.sum()
    val centre = points.zip(weights) { point, weight -> point * weight }.reduce(Offset::plus) / total
    val spread = points.zip(weights) { point, weight -> (point - centre).getDistanceSquared() * weight }.sum()
    return Frame(centre, sqrt(spread / total))
}

/** The shape's outline in evenly spaced points, centred on (0, 0) and one unit in size. */
private fun unitOutline(shape: MiniGameShape): List<Offset> {
    val points = resample(shape.points, SAMPLES, closed = true)
    val frame = frameOf(points, evenWeights)
    return points.map { (it - frame.centre) / frame.radius }
}

private fun List<Offset>.placed(frame: Frame, tiltDegrees: Int): List<Offset> {
    val radians = Math.toRadians(tiltDegrees.toDouble())
    val across = cos(radians).toFloat() * frame.radius
    val up = sin(radians).toFloat() * frame.radius
    return map { frame.centre + Offset(it.x * across - it.y * up, it.x * up + it.y * across) }
}

private fun fit(drawn: List<Offset>, frame: Frame, outline: List<Offset>): Fit {
    val gaps = drawn.map { distanceToLine(it, outline, closed = true) / frame.radius }
    val missed = outline.map { distanceToLine(it, drawn, closed = false) / frame.radius }
    return Fit(outline, gaps, (gaps.sum() + missed.sum()) / (2 * SAMPLES))
}
