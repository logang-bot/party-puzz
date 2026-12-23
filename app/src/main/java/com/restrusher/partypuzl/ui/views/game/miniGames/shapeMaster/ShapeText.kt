package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape

@StringRes
internal fun MiniGameShape.nameRes(): Int = when (this) {
    MiniGameShape.CIRCLE -> R.string.shape_circle
    MiniGameShape.SQUARE -> R.string.shape_square
    MiniGameShape.TRIANGLE -> R.string.shape_triangle
    MiniGameShape.HEART -> R.string.shape_heart
    MiniGameShape.STAR -> R.string.shape_star
    MiniGameShape.HEXAGON -> R.string.shape_hexagon
    MiniGameShape.DIAMOND -> R.string.shape_diamond
    MiniGameShape.BOLT -> R.string.shape_bolt
}

/** "Draw a star": a whole sentence each, as the article changes with the shape in Spanish. */
@StringRes
internal fun MiniGameShape.drawRes(): Int = when (this) {
    MiniGameShape.CIRCLE -> R.string.shape_draw_circle
    MiniGameShape.SQUARE -> R.string.shape_draw_square
    MiniGameShape.TRIANGLE -> R.string.shape_draw_triangle
    MiniGameShape.HEART -> R.string.shape_draw_heart
    MiniGameShape.STAR -> R.string.shape_draw_star
    MiniGameShape.HEXAGON -> R.string.shape_draw_hexagon
    MiniGameShape.DIAMOND -> R.string.shape_draw_diamond
    MiniGameShape.BOLT -> R.string.shape_draw_bolt
}

@StringRes
internal fun ShapeVerdict.textRes(): Int = when (this) {
    ShapeVerdict.FLAWLESS -> R.string.shape_master_flawless
    ShapeVerdict.SHARP -> R.string.shape_master_sharp
    ShapeVerdict.GOOD -> R.string.shape_master_good
    ShapeVerdict.WOBBLY -> R.string.shape_master_wobbly
    ShapeVerdict.LOST -> R.string.shape_master_lost
}

/** The line under the drawing: what to do, or why the last line didn't count. */
@StringRes
internal fun ShapeMasterState.hintRes(): Int = when {
    problem == InkProblem.TOO_SMALL -> R.string.shape_master_too_small
    problem == InkProblem.MISSED_DOT -> R.string.shape_master_missed_dot
    phase == ShapeMasterPhase.DRAW -> R.string.shape_master_hint_draw
    else -> R.string.shape_master_hint_ready
}
