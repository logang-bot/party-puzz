package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.BrandTeal
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.AccentPillButton
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomNextCard
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FitToHeight
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameScene
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChip
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChipValue
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneHud
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

/** From the wrong tap to the results: long enough to see the right tile go last. */
internal const val SIMON_OUT_SECONDS = 2.3f
private const val CLEAR_SECONDS = 0.5f

private val StageHeight = 818.dp
private val StageWidth = 396.dp
private val BoardTop = 172.dp

/** One player's whole turn. Every phase shares the same layout, so nothing jumps between them. */
@Composable
internal fun SimonScene(state: SimonSaysState, motion: SimonMotion, actions: SimonActions, modifier: Modifier = Modifier) {
    val player = state.currentPlayer ?: return
    val tint = playerTint(state.currentIndex)
    val verdict = state.verdict(motion.phase)
    MiniGameScene(wash = tint.primary, modifier = modifier) {
        Canvas(Modifier.fillMaxSize()) { drawPlayerWash(tint) }
        verdict?.let { SimonResultTint(it) }
        FitToHeight(StageHeight, Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), StageWidth) {
            val boardPlace = Modifier.align(Alignment.TopCenter).offset(y = BoardTop)
            verdict?.let { SimonResultMark(it, Modifier.align(Alignment.TopCenter).offset(y = BoardTop + SIMON_TILE_HEIGHT.dp + 6.dp - 300.dp)) }
            SceneHud { SceneChip(stringResource(R.string.simon_says_round), trailing = { SceneChipValue(state.round.toString()) }) }
            SimonHeader(player, state.phase, tint, motion.seconds, Modifier.offset(y = 74.dp))
            state.next?.let { SimonFooter(it, state, actions.onPass, Modifier.align(Alignment.BottomCenter)) }
            SimonBoard(state, tint, motion, actions, boardPlace)
        }
    }
}

/** The clock of the phase being played. Only the two endings are scripted. */
@Composable
internal fun rememberSimonPhaseClock(phase: SimonSaysPhase, animate: Boolean): SceneClock = key(phase) {
    rememberSceneClock(if (phase == SimonSaysPhase.OUT) SIMON_OUT_SECONDS else CLEAR_SECONDS, frozen = !animate)
}

private fun SimonSaysState.verdict(clock: SceneClock): SimonVerdict? = when (phase) {
    SimonSaysPhase.CLEAR -> SimonVerdict(correct = true, clock = clock, at = 0f)
    SimonSaysPhase.OUT -> SimonVerdict(correct = false, clock = clock, at = SIMON_BURST_AT)
    else -> null
}

/** The player's colour over the whole screen, strongest at the top. */
private fun DrawScope.drawPlayerWash(tint: PlayerTint) {
    drawRect(Brush.verticalGradient(listOf(tint.primary.copy(alpha = 0.12f), tint.secondary.copy(alpha = 0.18f))))
    val ellipse = GlowEllipse(Offset(size.width / 2f, 0f), Size(size.width * 1.1f, size.height * 0.38f))
    drawEllipseGlow(tint.primary.copy(alpha = 0.4f), ellipse, fadeStop = 0.78f)
}

@Composable
private fun SimonFooter(next: Player, state: SimonSaysState, onPass: () -> Unit, modifier: Modifier = Modifier) {
    if (state.phase == SimonSaysPhase.CLEAR) {
        AccentPillButton(
            text = stringResource(R.string.simon_says_pass_to, next.nickName.substringBefore(" ")),
            color = BrandTeal,
            onClick = onPass,
            trailingIconRes = R.drawable.ic_keyboard_arrow_right,
            modifier = modifier.padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
        )
    } else {
        BottomNextCard(next, state.then, modifier.padding(start = 16.dp, end = 16.dp, bottom = 20.dp))
    }
}

internal val previewSimonState = SimonSaysState(players = introPreviewPlayers, sequence = listOf(1, 0, 3, 2))

internal val previewSimonMiss = previewSimonState.copy(phase = SimonSaysPhase.OUT, done = 2, miss = SimonMiss(tapped = 2, answer = 3))

@Composable
private fun SimonScenePreviewAt(state: SimonSaysState, atSeconds: Float, animate: Boolean = true) {
    SimonScene(state, SimonMotion(rememberSceneClock(atSeconds, frozen = true), { 0.3f }, animate), SimonActions())
}

@Preview(name = "SimonScene – Ready", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun SimonScenePreview() {
    SimonScenePreviewAt(previewSimonState, 0f)
}

@Preview(name = "SimonScene – Dark, correct", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonSceneDarkPreview() {
    SimonScenePreviewAt(previewSimonState.copy(phase = SimonSaysPhase.CLEAR, done = 4), 1f)
}

@Preview(name = "SimonScene – Shatter", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun SimonSceneShatterPreview() {
    SimonScenePreviewAt(previewSimonMiss, 0.6f)
}

@Preview(name = "SimonScene – Reduce motion miss, short phone", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun SimonSceneCalmMissPreview() {
    SimonScenePreviewAt(previewSimonMiss, SIMON_OUT_SECONDS, animate = false)
}
