package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.theme.DarkSceneTheme
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.common.MiniGameCountdownOverlay
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion

private val CountdownBlur = 40.dp
private const val REVEAL_MS = HotPotatoViewModel.REVEAL_DURATION_MS.toInt()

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
    Box(modifier = modifier.fillMaxSize().then(passable)) {
        Box(Modifier.fillMaxSize().obscured(countingDown)) {
            PotatoPhaseScene(uiState, { ambient.value }, animate, onContinue)
        }
        AnimatedVisibility(visible = countingDown, enter = fadeIn(tween(REVEAL_MS)), exit = fadeOut(tween(REVEAL_MS))) {
            DarkSceneTheme { MiniGameCountdownOverlay(uiState.countdownValue, Modifier.fillMaxSize()) }
        }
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

/**
 * Hides the holder until the countdown clears. Blur does nothing before Android 12, so older
 * phones get a near-solid cover instead.
 */
@Composable
private fun Modifier.obscured(obscured: Boolean): Modifier {
    val amount by animateFloatAsState(if (obscured) 1f else 0f, tween(REVEAL_MS), label = "obscured")
    if (amount == 0f) return this
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return blur(CountdownBlur * amount)
    return drawWithContent {
        drawContent()
        drawRect(MiniGameSceneBase.copy(alpha = 0.95f * amount))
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
