package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.SimonCorrectText
import com.restrusher.partypuzl.ui.theme.SimonWrongText
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.Dimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private const val RING_TURN_SECONDS = 6f

private val OutDimming = Dimming(saturation = 0.2f, brightness = 0.8f)

/** Whose turn it is, and what they should be doing. */
@Composable
internal fun SimonHeader(player: Player, phase: SimonSaysPhase, tint: PlayerTint, seconds: () -> Float, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        RingedPhoto(player, tint, seconds, if (phase == SimonSaysPhase.OUT) Modifier.dimmed(OutDimming) else Modifier)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
            Text(
                text = player.nickName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFamily = displayFontFamily, fontSize = 28.sp, lineHeight = 1.1.em, color = Color.White)
            )
            Text(
                text = stringResource(phase.hintRes()).uppercase(),
                style = TextStyle(fontFamily = bodyFontFamily, fontSize = 13.sp, letterSpacing = 0.14.em, color = phase.hintColor(tint)),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}

@Composable
private fun RingedPhoto(player: Player, tint: PlayerTint, seconds: () -> Float, modifier: Modifier = Modifier) {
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

private fun SimonSaysPhase.hintRes(): Int = when (this) {
    SimonSaysPhase.READY -> R.string.simon_says_ready_hint
    SimonSaysPhase.WATCH -> R.string.simon_says_watch_hint
    SimonSaysPhase.TURN -> R.string.simon_says_turn_hint
    SimonSaysPhase.CLEAR -> R.string.simon_says_clear_hint
    SimonSaysPhase.OUT -> R.string.simon_says_out_hint
}

private fun SimonSaysPhase.hintColor(tint: PlayerTint): Color = when (this) {
    SimonSaysPhase.CLEAR -> SimonCorrectText
    SimonSaysPhase.OUT -> SimonWrongText
    else -> lerp(tint.primary, Color.White, 0.5f)
}

@Preview(name = "SimonHeader", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun SimonHeaderPreview() {
    SimonHeader(introPreviewPlayers[0], SimonSaysPhase.READY, playerTint(0), { 0f }, Modifier.padding(vertical = 16.dp))
}

@Preview(name = "SimonHeader – Dark, out", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonHeaderDarkPreview() {
    SimonHeader(introPreviewPlayers[1], SimonSaysPhase.OUT, playerTint(1), { 0f }, Modifier.padding(vertical = 16.dp))
}
