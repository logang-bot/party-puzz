package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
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

@Composable
fun TapWarScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TapWarViewModel = hiltViewModel()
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
        TapWarContent(uiState, tints, viewModel::onTap)
        MiniGameResultGate(
            ended = uiState.phase == TapWarPhase.OVER,
            spec = { uiState.resultSpec(GamePlayersList.PlayersList) },
            onContinue = { onGameFinished(uiState.outcome()) },
            beatMs = TAP_ENDING_MS
        )
    }
}

@Composable
internal fun TapWarContent(
    uiState: TapWarState,
    tints: Map<DuelSeat, PlayerTint>,
    onTap: (DuelSeat) -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = TapMotion(rememberTapEnding(uiState.phase == TapWarPhase.OVER), animate = !rememberReduceMotion())
    val hint = tapHint(uiState.phase)
    val layers = DuelLayers(
        backdrop = { TapHalfBackdrop(tints.getValue(it).primary, glowStrength(uiState.leadOf(it))) },
        half = { TapHalf(uiState, it, tints, motion, hint, onTap = { onTap(it) }) },
        band = { TapBand(uiState, tints, motion) }
    )
    CountdownCover(SceneCountdown(uiState.phase == TapWarPhase.COUNTDOWN, uiState.countdownValue), modifier, blur = 16.dp) {
        DuelScene(layers)
    }
}

@Composable
private fun tapHint(phase: TapWarPhase): String? {
    val starting = rememberStartHint(started = phase != TapWarPhase.COUNTDOWN)
    return if (starting && phase == TapWarPhase.PLAY) stringResource(R.string.tap_war_start_hint) else null
}

@Preview(name = "TapWarContent", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun TapWarContentPreview() {
    TapWarContent(previewTapState, previewTapTints, {})
}

@Preview(name = "TapWarContent – Dark, over, short phone", showBackground = true, widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapWarContentDarkPreview() {
    TapWarContent(previewTapOver, previewTapTints, {})
}

@Preview(name = "TapWarContent – Countdown", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun TapWarContentCountdownPreview() {
    TapWarContent(previewTapState.copy(phase = TapWarPhase.COUNTDOWN), previewTapTints, {})
}
