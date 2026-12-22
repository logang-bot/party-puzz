package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

/** The avatar with its solid ring; the glow and the dashed ring are drawn outside this. */
internal val RingAvatarSize = 220.dp

private const val DASHED_TURN_SECONDS = 24f

/**
 * Whoever's turn it is, large: their photo in a spinning ring of their two colours, with a slow
 * dashed ring and a glow around it. [turnSeconds] is how long the ring takes to go round once.
 */
@Composable
internal fun SpinningRingAvatar(
    player: Player,
    tint: PlayerTint,
    seconds: () -> Float,
    modifier: Modifier = Modifier,
    photoModifier: Modifier = Modifier,
    turnSeconds: Float = 6f
) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(RingAvatarSize)) {
        Canvas(modifier = Modifier.requiredSize(400.dp)) {
            drawCircle(Brush.radialGradient(0f to tint.primary.copy(alpha = 0.44f), 0.45f to tint.primary.copy(alpha = 0.15f), 0.7f to Color.Transparent))
            rotate(loopPhase(seconds(), DASHED_TURN_SECONDS) * 360f) { drawDashedRing(tint.primary) }
            rotate(loopPhase(seconds(), turnSeconds) * 360f) { drawColourRing(tint) }
        }
        CirclePlayerAvatar(player = player, size = 196.dp, modifier = photoModifier)
    }
}

private fun DrawScope.drawDashedRing(color: Color) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
    drawCircle(color.copy(alpha = 0.53f), radius = 157.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = dashes))
}

private fun DrawScope.drawColourRing(tint: PlayerTint) {
    val glow = 154.dp.toPx()
    drawCircle(Brush.radialGradient(0.6f to tint.primary.copy(alpha = 0.47f), 1f to Color.Transparent, center = center, radius = glow), glow)
    drawCircle(Brush.sweepGradient(listOf(tint.primary, tint.secondary, tint.primary), Offset(center.x, center.y)), radius = 108.dp.toPx())
}

@Preview(name = "SpinningRingAvatar", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun SpinningRingAvatarPreview() {
    SpinningRingAvatar(introPreviewPlayers[0], playerTint(0), { 0f }, Modifier.padding(60.dp))
}

@Preview(name = "SpinningRingAvatar – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SpinningRingAvatarDarkPreview() {
    SpinningRingAvatar(introPreviewPlayers[1], playerTint(1), { 0f }, Modifier.padding(60.dp))
}
