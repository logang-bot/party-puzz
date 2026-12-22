package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRingSet
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRings
import com.restrusher.partypuzl.ui.views.game.miniGames.common.cameraShake
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** When the tapped tile bursts, and when the right one follows, in seconds after the mistake. */
internal const val SIMON_BURST_AT = 0.34f
private const val ANSWER_BURST_AT = 1.05f

private val TileGap = 12.dp
private val TileWidth = SIMON_TILE_WIDTH.dp
private val TileHeight = SIMON_TILE_HEIGHT.dp
private val BurstRing = ShockRingSet(listOf(Color.White), start = SIMON_BURST_AT, stagger = 0f, firstWidth = 5.dp)

/** The clocks a board moves by. [phase] starts with the phase; without [animate] a mistake breaks nothing. */
@Immutable
internal data class SimonMotion(val phase: SceneClock, val seconds: () -> Float, val animate: Boolean)

/** What the player can do. */
@Immutable
internal data class SimonActions(val onStart: () -> Unit = {}, val onTile: (Int) -> Unit = {}, val onPass: () -> Unit = {})

/** The four tiles around the hub, which shatter one after another when the wrong one is tapped. */
@Composable
internal fun SimonBoard(state: SimonSaysState, tint: PlayerTint, motion: SimonMotion, actions: SimonActions, modifier: Modifier = Modifier) {
    val shattering = state.miss != null && motion.animate
    val shake = if (shattering) Modifier.cameraShake(motion.phase, SceneBeat(SIMON_BURST_AT, 0.7f)) else Modifier
    Box(modifier = modifier.size(TileWidth * 2 + TileGap, TileHeight * 2 + TileGap).then(shake)) {
        repeat(SIMON_TILE_COUNT) { tile ->
            SimonTile(
                tile = tile,
                look = state.lookOf(tile),
                seconds = motion.seconds,
                onTap = if (state.phase == SimonSaysPhase.TURN) ({ actions.onTile(tile) }) else null,
                breaking = state.miss?.let { SimonTileBreak(motion.phase, if (motion.animate) it.burstAt(tile) else null) },
                modifier = Modifier.offset(tileX(tile), tileY(tile)).zIndex(if (tile == state.litTile) 1f else 0f)
            )
        }
        if (state.miss == null || motion.animate) {
            SimonHub(state, tint, motion.seconds, actions.onStart, Modifier.align(Alignment.Center).zIndex(2f).leavingWith(state.miss, motion.phase))
        }
        state.miss?.takeIf { motion.animate }?.let { miss ->
            Box(contentAlignment = Alignment.Center, modifier = Modifier.offset(tileX(miss.tapped), tileY(miss.tapped)).size(TileWidth, TileHeight).zIndex(3f)) {
                ShockRings(BurstRing, motion.phase)
            }
        }
    }
}

private fun SimonSaysState.lookOf(tile: Int): SimonTileLook = when {
    tile == miss?.tapped -> SimonTileLook.WRONG
    tile == miss?.answer -> SimonTileLook.ANSWER
    phase == SimonSaysPhase.CLEAR -> SimonTileLook.HAPPY
    tile == litTile -> SimonTileLook.LIT
    phase == SimonSaysPhase.TURN || phase == SimonSaysPhase.OUT -> SimonTileLook.AWAKE
    else -> SimonTileLook.SLEEP
}

/** The tapped tile goes first, then its neighbours, and the right one last, so everyone sees the answer. */
private fun SimonMiss.burstAt(tile: Int): Float = when (tile) {
    tapped -> SIMON_BURST_AT
    answer -> ANSWER_BURST_AT
    else -> SIMON_BURST_AT + 0.1f + if (isRightTile(tile)) 0.07f else 0f
}

private fun tileX(tile: Int): Dp = if (isRightTile(tile)) TileWidth + TileGap else 0.dp

private fun tileY(tile: Int): Dp = if (isLowTile(tile)) TileHeight + TileGap else 0.dp

private fun Modifier.leavingWith(miss: SimonMiss?, clock: SceneClock): Modifier =
    if (miss == null) this else graphicsLayer { alpha = 1f - clock.progress(SIMON_BURST_AT, 0.25f) }

@Composable
private fun SimonBoardPreviewBox(state: SimonSaysState, atSeconds: Float) {
    val motion = SimonMotion(rememberSceneClock(atSeconds, frozen = true), { 0.3f }, animate = true)
    SimonBoard(state, playerTint(0), motion, SimonActions(), Modifier.padding(24.dp))
}

@Preview(name = "SimonBoard – Watch", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun SimonBoardPreview() {
    SimonBoardPreviewBox(previewSimonState.copy(phase = SimonSaysPhase.WATCH, litTile = 3, done = 3), 0f)
}

@Preview(name = "SimonBoard – Dark, shatter", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonBoardDarkPreview() {
    SimonBoardPreviewBox(previewSimonMiss, 0.6f)
}
