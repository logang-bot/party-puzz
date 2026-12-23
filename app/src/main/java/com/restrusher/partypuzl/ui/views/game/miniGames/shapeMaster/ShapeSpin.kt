package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import kotlin.math.pow
import kotlin.math.roundToInt

/** How long the light runs round the shapes before it lands. */
internal const val SHAPE_SPIN_SECONDS = 2.3f

private const val FULL_LAPS = 2

/** The shape the light is on at [seconds]: two laps, slowing down by 1 − (1 − t)^2.4, then on to [target]. */
internal fun litShape(seconds: Float, target: MiniGameShape): MiniGameShape {
    val shapes = MiniGameShape.entries
    val progress = (seconds / SHAPE_SPIN_SECONDS).coerceIn(0f, 1f)
    val steps = shapes.size * FULL_LAPS + target.ordinal
    return shapes[(steps * (1f - (1f - progress).pow(2.4f))).roundToInt() % shapes.size]
}
