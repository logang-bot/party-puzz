package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DrainingBand
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** The clock between the players, with a photo at each end of the tug of war. It stops when someone wins. */
@Composable
internal fun TapBand(state: TapWarState, tints: Map<DuelSeat, PlayerTint>, motion: TapMotion, modifier: Modifier = Modifier) {
    DrainingBand(running = state.phase == TapWarPhase.PLAY, seconds = TAP_WAR_SECONDS, modifier = modifier) {
        BandPhoto(
            player = state.side(DuelSeat.BOTTOM).player,
            tint = tints.getValue(DuelSeat.BOTTOM),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp)
        )
        BandPhoto(
            player = state.side(DuelSeat.TOP).player,
            tint = tints.getValue(DuelSeat.TOP),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp).rotate(180f)
        )
        TapTrack(state, tints, motion)
    }
}

@Composable
private fun BandPhoto(player: Player, tint: PlayerTint, modifier: Modifier = Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(tint.primary, tint.secondary)), CircleShape).padding(3.dp)) {
        CirclePlayerAvatar(player = player, size = 42.dp)
    }
}

@Preview(name = "TapBand", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun TapBandPreview() {
    TapBand(previewTapState, previewTapTints, TapMotion(rememberSceneClock(1f), animate = true), Modifier.height(80.dp))
}

@Preview(name = "TapBand – Dark, won", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapBandDarkPreview() {
    TapBand(previewTapOver, previewTapTints, TapMotion(rememberSceneClock(1f), animate = true), Modifier.height(80.dp))
}
