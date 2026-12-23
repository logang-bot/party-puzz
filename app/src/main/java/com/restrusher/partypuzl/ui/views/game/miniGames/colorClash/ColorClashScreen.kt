package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CountdownCover
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneCountdown
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelLayers
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelScene
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.rememberStartHint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rosterTint
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultGate

/** Long enough for the last burst to finish before the results flash in. */
private const val LAST_BURST_MS = 800L

@Composable
fun ColorClashScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ColorClashViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackPressToExit(
        warningMessage = stringResource(R.string.press_back_again_to_exit),
        onExit = onAbortGame
    )
    val tints = remember {
        DuelSeat.entries.associateWith { rosterTint(uiState.side(it).player, GamePlayersList.PlayersList) }
    }
    Box(modifier = modifier.fillMaxSize()) {
        ColorClashContent(uiState, tints, viewModel::onTap)
        MiniGameResultGate(
            ended = uiState.phase == ColorClashPhase.OVER,
            spec = { uiState.resultSpec(GamePlayersList.PlayersList) },
            onContinue = { onGameFinished(uiState.outcome()) },
            beatMs = LAST_BURST_MS
        )
    }
}

@Composable
internal fun ColorClashContent(
    uiState: ColorClashState,
    tints: Map<DuelSeat, PlayerTint>,
    onTap: (DuelSeat, Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val animate = !rememberReduceMotion()
    val hint = clashHint(uiState.phase)
    val bottomClock = rememberClashClock(uiState.side(DuelSeat.BOTTOM).effect)
    val topClock = rememberClashClock(uiState.side(DuelSeat.TOP).effect)
    val clocks = mapOf(DuelSeat.BOTTOM to bottomClock, DuelSeat.TOP to topClock)
    val layers = DuelLayers(
        backdrop = { ClashHalfBackdrop(uiState.side(it).effect, tints.getValue(it).primary, clocks.getValue(it)) },
        half = { seat ->
            val motion = ClashMotion(clocks.getValue(seat), animate)
            ClashHalf(uiState, seat, motion, hint, { onTap(seat, it) }, Modifier.align(Alignment.TopCenter))
        },
        band = { ClashBand(uiState, tints, animate) }
    )
    CountdownCover(SceneCountdown(uiState.phase == ColorClashPhase.COUNTDOWN, uiState.countdownValue), modifier, blur = 16.dp) {
        DuelScene(layers)
    }
}

@Composable
private fun clashHint(phase: ColorClashPhase): String? {
    val starting = rememberStartHint(started = phase >= ColorClashPhase.PLAY)
    return when {
        phase == ColorClashPhase.LAST_POINT -> stringResource(R.string.color_clash_last_point)
        phase == ColorClashPhase.PLAY && starting -> stringResource(R.string.color_clash_start_hint)
        else -> null
    }
}

@Preview(name = "ColorClashContent", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ColorClashContentPreview() {
    ColorClashContent(previewClashState, previewClashTints, { _, _ -> })
}

@Preview(name = "ColorClashContent – Dark, last point, short phone", showBackground = true, widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ColorClashContentDarkPreview() {
    ColorClashContent(previewClashState.copy(phase = ColorClashPhase.LAST_POINT), previewClashTints, { _, _ -> })
}

@Preview(name = "ColorClashContent – Countdown", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ColorClashContentCountdownPreview() {
    ColorClashContent(previewClashState.copy(phase = ColorClashPhase.COUNTDOWN, round = null), previewClashTints, { _, _ -> })
}
