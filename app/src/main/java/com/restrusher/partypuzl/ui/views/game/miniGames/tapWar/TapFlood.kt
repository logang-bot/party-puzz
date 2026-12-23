package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val FLOOD_SECONDS = 0.38f
private const val FILL_SECONDS = 0.25f

private val FloodEasing = CubicBezierEasing(0.3f, 0.8f, 0.3f, 1f)

/** How far a flood runs past the bottom of a half, to cover the system bars too. */
private val PastTheEdge = 160.dp

/**
 * The winner's [color] taking a half: it pours from the band over the loser's, and fills in on
 * the winner's own. Without animation both only fade in.
 */
@Composable
internal fun TapFlood(color: Color, fate: TapFate, motion: TapMotion, modifier: Modifier = Modifier) {
    val pours = fate == TapFate.LOST && motion.animate
    Canvas(modifier.fillMaxSize()) {
        if (pours) drawFlood(color, reach = FloodEasing.transform(motion.ending.progress(0f, FLOOD_SECONDS)))
        else drawFlood(color, alpha = easeOut(motion.ending.progress(0f, FILL_SECONDS)))
    }
}

private fun DrawScope.drawFlood(color: Color, reach: Float = 1f, alpha: Float = 1f) {
    val height = (size.height + PastTheEdge.toPx()) * reach
    if (height <= 0f) return
    val fill = Brush.verticalGradient(listOf(color, lerp(color, MiniGameSceneBase, 0.35f)), endY = height)
    drawRect(fill, size = size.copy(height = height), alpha = alpha)
}

@Preview(name = "TapFlood – pouring in", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun TapFloodPreview() {
    TapFlood(playerTint(0).primary, TapFate.LOST, TapMotion(rememberSceneClock(0.06f, frozen = true), animate = true))
}

@Preview(name = "TapFlood – Dark, own half", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapFloodDarkPreview() {
    TapFlood(playerTint(1).primary, TapFate.WON, TapMotion(rememberSceneClock(1f, frozen = true), animate = true))
}
