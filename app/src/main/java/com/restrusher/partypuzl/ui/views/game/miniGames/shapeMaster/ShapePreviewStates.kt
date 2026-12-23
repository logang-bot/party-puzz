package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers
import kotlin.math.PI
import kotlin.math.sin

internal val previewReadyState = ShapeMasterState(players = introPreviewPlayers, phase = ShapeMasterPhase.READY)

internal val previewDrawingState = previewReadyState.copy(phase = ShapeMasterPhase.DRAW, ink = previewInk(0.03f).take(98))

/** The first player's finished drawing, wobbling in and out by [wobble]. */
internal fun previewScoredState(wobble: Float): ShapeMasterState {
    val ink = previewInk(wobble)
    val result = scoreShape(ink, MiniGameShape.STAR)
    return previewReadyState.copy(phase = ShapeMasterPhase.SCORED, ink = ink, result = result, scores = listOf(result.percent))
}

/** The turn of the player after [scores], waiting for them to draw. */
internal fun previewLaterTurn(scores: List<Int>): ShapeMasterState = previewReadyState.copy(turn = scores.size, scores = scores)

private fun previewInk(wobble: Float): List<Offset> {
    val outline = MiniGameShape.STAR.points
    return resample(outline + outline.first(), 151, closed = false)
        .mapIndexed { i, p -> p * 128f * (1f + wobble * sin(9 * i * 2 * PI / 150).toFloat()) }
}
