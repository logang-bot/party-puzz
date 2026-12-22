package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.fadeInWhen
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultGate

private const val SLIDE_MS = 500
private const val OUT_BEAT_MS = (SIMON_OUT_SECONDS * 1000).toLong()

private val SlideEasing = CubicBezierEasing(0.45f, 0f, 0.55f, 1f)

@Composable
fun SimonSaysScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SimonSaysViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackPressToExit(
        warningMessage = stringResource(R.string.press_back_again_to_exit),
        onExit = onAbortGame
    )
    Box(modifier = modifier.fillMaxSize()) {
        SimonSaysContent(uiState, SimonActions(viewModel::onStart, viewModel::onTileTapped, viewModel::onPass))
        MiniGameResultGate(
            ended = uiState.phase == SimonSaysPhase.OUT,
            spec = { uiState.resultSpec() },
            onContinue = { onGameFinished(MiniGameOutcome.Losers(listOfNotNull(uiState.loser?.nickName))) },
            beatMs = OUT_BEAT_MS
        )
    }
}

/** The current turn. When the phone is passed, the next player's slides in over the one just cleared. */
@Composable
internal fun SimonSaysContent(uiState: SimonSaysState, actions: SimonActions, modifier: Modifier = Modifier) {
    val animate = !rememberReduceMotion()
    val ambient = rememberAmbientSeconds(animate)
    AnimatedContent(
        targetState = uiState,
        contentKey = { it.turnCount },
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
        label = "simonTurn",
        modifier = modifier.fillMaxSize().background(MiniGameSceneBase)
    ) { state ->
        val motion = SimonMotion(rememberSimonPhaseClock(state.phase, animate), { ambient.value }, animate)
        SimonScene(state, motion, actions, Modifier.slidingTurn(this).fadeInWhen(!animate))
    }
}

/** In from the right and out to the left, tilting up to 6° on the way. */
@Composable
private fun Modifier.slidingTurn(scope: AnimatedVisibilityScope): Modifier {
    val slide by scope.transition.animateFloat(transitionSpec = { tween(SLIDE_MS, easing = SlideEasing) }, label = "turnSlide") {
        when (it) {
            EnterExitState.PreEnter -> 1f
            EnterExitState.Visible -> 0f
            EnterExitState.PostExit -> -1f
        }
    }
    return graphicsLayer {
        translationX = slide * size.width
        rotationZ = slide * 6f
    }
}

@Preview(name = "SimonSaysContent – Your turn", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun SimonSaysContentPreview() {
    SimonSaysContent(previewSimonState.copy(phase = SimonSaysPhase.TURN, done = 1), SimonActions())
}

@Preview(name = "SimonSaysContent – Dark, watch", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonSaysContentDarkPreview() {
    SimonSaysContent(previewSimonState.copy(phase = SimonSaysPhase.WATCH, litTile = 1, done = 1), SimonActions())
}
