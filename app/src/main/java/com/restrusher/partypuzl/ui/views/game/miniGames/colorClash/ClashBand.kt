package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DrainingBand
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val SCORE_POP_SECONDS = 0.35f

/** The clock between the players, with each one's score at their right hand and the color to tap in the middle. */
@Composable
internal fun ClashBand(state: ColorClashState, tints: Map<DuelSeat, PlayerTint>, animate: Boolean, modifier: Modifier = Modifier) {
    DrainingBand(running = state.phase >= ColorClashPhase.PLAY, seconds = CLASH_SECONDS, modifier = modifier) {
        ClashScore(
            side = state.side(DuelSeat.TOP),
            tint = tints.getValue(DuelSeat.TOP),
            animate = animate,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 12.dp).rotate(180f)
        )
        ClashScore(
            side = state.side(DuelSeat.BOTTOM),
            tint = tints.getValue(DuelSeat.BOTTOM),
            animate = animate,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 12.dp)
        )
        ClashTargetDisc(state.round, animate, Modifier.align(Alignment.Center))
    }
}

@Composable
private fun ClashScore(side: ClashSide, tint: PlayerTint, animate: Boolean, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxHeight()
    ) {
        Box(Modifier.background(Brush.linearGradient(listOf(tint.primary, tint.secondary)), CircleShape).padding(3.dp)) {
            CirclePlayerAvatar(player = side.player, size = 42.dp)
        }
        key(side.score) { ScoreNumber(side.score, animate && side.score > 0) }
    }
}

@Composable
private fun ScoreNumber(score: Int, animate: Boolean) {
    val clock = rememberSceneClock(SCORE_POP_SECONDS, frozen = !animate)
    Text(
        text = score.toString(),
        style = TextStyle(fontFamily = bodyFontFamily, fontSize = 46.sp, color = Color.White, textAlign = TextAlign.Center),
        maxLines = 1,
        modifier = Modifier.widthIn(min = 42.dp).graphicsLayer {
            val scale = keyframes(easeOut(clock.progress(0f, SCORE_POP_SECONDS)), 0f to 0.6f, 0.5f to 1.25f, 1f to 1f)
            scaleX = scale
            scaleY = scale
        }
    )
}

@Preview(name = "ClashBand", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun ClashBandPreview() {
    Box(Modifier.padding(vertical = 40.dp).height(80.dp).fillMaxSize()) { ClashBand(previewClashState, previewClashTints, animate = false) }
}

@Preview(name = "ClashBand – Dark, countdown", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashBandDarkPreview() {
    val waiting = previewClashState.copy(phase = ColorClashPhase.COUNTDOWN, round = null)
    Box(Modifier.padding(vertical = 40.dp).height(80.dp).fillMaxSize()) { ClashBand(waiting, previewClashTints, animate = false) }
}
