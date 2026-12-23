package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelHalfHeader
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelHint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.onTouchDown
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** Where a tap from an accessibility service lands: under the name. */
private val SpokenTapSpot = Offset(198f, 330f)

/** One player's half, as they see it: the seconds, themselves, their splashes, and the winner's colour at the end. */
@Composable
internal fun TapHalf(
    state: TapWarState,
    seat: DuelSeat,
    tints: Map<DuelSeat, PlayerTint>,
    motion: TapMotion,
    hint: String?,
    onTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val side = state.side(seat)
    val fate = state.fateOf(seat)
    val light = TapLight(tints.getValue(seat), glowStrength(state.leadOf(seat)))
    val splashes = remember { TapSplashes() }
    val land = { at: Offset ->
        if (state.phase == TapWarPhase.PLAY) {
            splashes.land(at)
            onTap()
        }
    }
    Box(modifier.fillMaxSize().onTouchDown(land).tappableByServices { land(SpokenTapSpot) }) {
        TapBandGlow(light.tint.primary, light.strength)
        state.winner?.let { winner -> if (fate != null) TapFlood(tints.getValue(winner).primary, fate, motion) }
        DuelHalfHeader(name = null, seconds = state.clock)
        TapAvatar(side, light, fate, motion, Modifier.align(Alignment.TopCenter).offset(y = 112.dp))
        TapName(side.player.nickName, fate, motion.ending, Modifier.offset(y = 258.dp))
        TapSplashLayer(splashes.latest, SplashLook(light.tint.primary, motion.animate))
        if (hint != null) DuelHint(hint, Modifier.align(Alignment.BottomCenter), Color.White)
    }
}

private fun Modifier.tappableByServices(tap: () -> Unit): Modifier = semantics(mergeDescendants = true) {
    role = Role.Button
    onClick {
        tap()
        true
    }
}

/** White while they play. Once the winner's colour is behind it, the name comes back in dark ink. */
@Composable
private fun TapName(name: String, fate: TapFate?, ending: SceneClock, modifier: Modifier = Modifier) {
    val returnsAt = if (fate == TapFate.LOST) 0.28f else 0.05f
    Text(
        text = name.substringBefore(' '),
        style = TextStyle(fontFamily = displayFontFamily, fontSize = 34.sp, color = if (fate == null) Color.White else BrandInk),
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp).graphicsLayer {
            alpha = if (fate == null) 1f else ending.progress(returnsAt, 0.15f)
        }
    )
}

@Preview(name = "TapHalf", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun TapHalfPreview() {
    val motion = TapMotion(rememberSceneClock(1f), animate = true)
    TapHalf(previewTapState, DuelSeat.BOTTOM, previewTapTints, motion, "TAP AS FAST AS YOU CAN", {})
}

@Preview(name = "TapHalf – Dark, beaten", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapHalfDarkPreview() {
    TapHalf(previewTapOver, DuelSeat.TOP, previewTapTints, TapMotion(rememberSceneClock(1f), animate = true), null, {})
}
