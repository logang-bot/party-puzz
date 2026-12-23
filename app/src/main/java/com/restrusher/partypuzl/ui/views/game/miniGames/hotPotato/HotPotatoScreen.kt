package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CountdownCover
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneCountdown
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion

@Composable
fun HotPotatoScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HotPotatoViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackPressToExit(
        warningMessage = stringResource(R.string.press_back_again_to_exit),
        onExit = onAbortGame
    )
    HotPotatoHaptics(uiState.phase)
    HotPotatoContent(
        uiState = uiState,
        onDoubleTapped = viewModel::onDoubleTapped,
        onContinue = { onGameFinished(MiniGameOutcome.Losers(listOfNotNull(uiState.holder?.nickName))) },
        modifier = modifier
    )
}

@Composable
internal fun HotPotatoContent(
    uiState: HotPotatoState,
    onDoubleTapped: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animate = !rememberReduceMotion()
    val countingDown = uiState.phase == HotPotatoPhase.COUNTDOWN
    val ambient = rememberAmbientSeconds(animate && !countingDown)
    val passable = if (uiState.phase == HotPotatoPhase.HOLD) Modifier.passOnDoubleTap(onDoubleTapped) else Modifier
    CountdownCover(SceneCountdown(countingDown, uiState.countdownValue), modifier.then(passable)) {
        PotatoPhaseScene(uiState, { ambient.value }, animate, onContinue)
    }
}

@Composable
private fun PotatoPhaseScene(uiState: HotPotatoState, seconds: () -> Float, animate: Boolean, onContinue: () -> Unit) {
    val turn = uiState.turn() ?: return
    val incoming = uiState.incomingTurn()
    val boom = uiState.boomSummary()
    when {
        uiState.phase == HotPotatoPhase.BOOM && boom != null ->
            if (animate) HotPotatoExplosion(turn, boom, seconds, onContinue) else HotPotatoCalmExplosion(turn, boom, onContinue)
        incoming != null -> PotatoPass(turn, incoming).let {
            if (animate) HotPotatoPassTransition(it, seconds) else HotPotatoPassCrossFade(it)
        }
        else -> HotPotatoHoldScreen(turn, seconds)
    }
}

/** Double-tapping anywhere passes the potato; accessibility services get it as a plain click. */
@Composable
private fun Modifier.passOnDoubleTap(onDoubleTapped: () -> Unit): Modifier {
    val label = stringResource(R.string.hot_potato_double_tap)
    return semantics {
        onClick(label) {
            onDoubleTapped()
            true
        }
    }.pointerInput(onDoubleTapped) { detectTapGestures(onDoubleTap = { onDoubleTapped() }) }
}

@Preview(name = "HotPotatoContent – Countdown", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoContentPreview() {
    HotPotatoContent(previewPotatoState.copy(phase = HotPotatoPhase.COUNTDOWN, incoming = null), {}, {})
}

@Preview(name = "HotPotatoContent – Dark, boom", showBackground = true, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoContentDarkPreview() {
    HotPotatoContent(previewPotatoState.copy(phase = HotPotatoPhase.BOOM, incoming = null), {}, {})
}
