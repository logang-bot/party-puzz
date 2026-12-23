package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val STEPS = 150

/** Lines a finger could draw, in dp from the dot. */
internal object InkSamples {

    fun perfect(shape: MiniGameShape, size: Float = 128f): List<Offset> =
        resample(shape.points + shape.points.first(), STEPS + 1, closed = false).map { it * size }

    /** [amount] is how far the line swings in and out, as a share of its distance from the dot. */
    fun wobbly(shape: MiniGameShape, amount: Float): List<Offset> =
        perfect(shape).mapIndexed { i, p -> p * (1f + amount * sin(9 * i * 2 * PI / STEPS).toFloat()) }

    fun tilted(shape: MiniGameShape, degrees: Double): List<Offset> {
        val cos = cos(Math.toRadians(degrees)).toFloat()
        val sin = sin(Math.toRadians(degrees)).toFloat()
        return perfect(shape).map { Offset(it.x * cos - it.y * sin, it.x * sin + it.y * cos) }
    }
}
