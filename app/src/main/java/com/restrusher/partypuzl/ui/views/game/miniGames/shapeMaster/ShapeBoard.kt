package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** The dot, the line around it, and how close it came once it is scored. */
@Composable
internal fun ShapeBoard(state: ShapeMasterState, tint: PlayerTint, motion: ShapeMotion, modifier: Modifier = Modifier) {
    val line = remember(state.ink) { linePath(state.ink) }
    val fit = remember(state.result) { linePath(state.result?.fit.orEmpty(), closed = true) }
    Canvas(modifier.fillMaxSize()) {
        fromDotInDp {
            drawBoardGlow(tint)
            if (state.phase == ShapeMasterPhase.READY && motion.animate) drawDotRipples(motion.seconds())
            drawDot(alpha = if (state.result == null) 1f else 0.35f)
            if (state.ink.size > 1) drawInk(line, tint)
            state.result?.let { drawCorrections(it, fit, motion.clock.progress(0.1f, 0.3f)) }
            if (state.phase == ShapeMasterPhase.DRAW) drawSpark(state.ink.last(), tint, motion.seconds())
        }
    }
}

/** Draws with (0, 0) on the dot and one unit to the dp, as the ink is stored. */
private fun DrawScope.fromDotInDp(draw: DrawScope.() -> Unit) {
    val dot = Offset(size.width / 2f, ShapeDotY.toPx())
    val dp = density
    withTransform({ translate(dot.x, dot.y); scale(dp, dp, Offset.Zero) }, draw)
}

private fun DrawScope.drawBoardGlow(tint: PlayerTint) {
    val glow = Brush.radialGradient(
        0f to tint.primary.copy(alpha = 0.25f), 0.5f to tint.primary.copy(alpha = 0.08f), 0.7f to Color.Transparent,
        center = Offset.Zero, radius = 200f
    )
    drawCircle(glow, 200f, Offset.Zero)
}

@Preview(name = "ShapeBoard – Drawing", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 640)
@Composable
private fun ShapeBoardPreview() {
    ShapeBoard(previewDrawingState, playerTint(0), ShapeMotion(rememberSceneClock(0f, frozen = true), { 0.3f }, animate = true))
}

@Preview(name = "ShapeBoard – Dark, scored", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeBoardDarkPreview() {
    ShapeBoard(previewScoredState(0.2f), playerTint(0), ShapeMotion(rememberSceneClock(2f, frozen = true), { 0.3f }, animate = true))
}
