package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private const val RING_TURN_SECONDS = 6f

/** A small photo in a spinning ring of the player's two colours, for the header of their turn. */
@Composable
internal fun RingedPhoto(player: Player, tint: PlayerTint, seconds: () -> Float, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(72.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            rotate(loopPhase(seconds(), RING_TURN_SECONDS) * 360f) { drawPhotoRing(tint) }
        }
        CirclePlayerAvatar(player = player, size = 62.dp)
    }
}

private fun DrawScope.drawPhotoRing(tint: PlayerTint) {
    val glow = size.minDimension * 0.85f
    drawCircle(Brush.radialGradient(0.5f to tint.primary.copy(alpha = 0.47f), 1f to Color.Transparent, center = center, radius = glow), glow)
    drawCircle(Brush.sweepGradient(listOf(tint.primary, tint.secondary, tint.primary), center))
}

@Preview(name = "RingedPhoto", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun RingedPhotoPreview() {
    RingedPhoto(introPreviewPlayers[0], playerTint(0), { 0f }, Modifier.padding(16.dp))
}

@Preview(name = "RingedPhoto – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RingedPhotoDarkPreview() {
    RingedPhoto(introPreviewPlayers[1], playerTint(1), { 0f }, Modifier.padding(16.dp))
}
