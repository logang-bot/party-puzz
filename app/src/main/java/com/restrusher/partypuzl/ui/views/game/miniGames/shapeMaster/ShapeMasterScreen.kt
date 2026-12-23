package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.fadeInWhen
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.slidingTurn
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultGate
import kotlinx.coroutines.delay

private const val PICK_MS = 3700L
private const val CALM_PICK_MS = 1500L
private const val PICK_KEY = -1

@Immutable
internal data class ShapeActions(
    val onPickShown: () -> Unit = {},
    val ink: InkActions = InkActions(),
    val onPass: () -> Unit = {}
)

@Composable
fun ShapeMasterScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShapeMasterViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BackPressToExit(
        warningMessage = stringResource(R.string.press_back_again_to_exit),
        onExit = onAbortGame
    )
    Box(modifier = modifier.fillMaxSize()) {
        ShapeMasterContent(uiState, viewModel.actions())
        MiniGameResultGate(
            ended = uiState.phase == ShapeMasterPhase.RESULTS,
            spec = { uiState.resultSpec() },
            onContinue = { onGameFinished(MiniGameOutcome.Losers(uiState.losers.map { it.nickName })) },
            skipBeat = true
        )
    }
}

/** The pick, then one turn after another, each sliding in over the last. */
@Composable
internal fun ShapeMasterContent(uiState: ShapeMasterState, actions: ShapeActions, modifier: Modifier = Modifier) {
    val animate = !rememberReduceMotion()
    val ambient = rememberAmbientSeconds(animate)
    LaunchedEffect(Unit) {
        delay(if (animate) PICK_MS else CALM_PICK_MS)
        actions.onPickShown()
    }
    AnimatedContent(
        targetState = uiState,
        contentKey = { if (it.phase == ShapeMasterPhase.PICK) PICK_KEY else it.turn },
        transitionSpec = { EnterTransition.None togetherWith ExitTransition.None },
        label = "shapeTurn",
        modifier = modifier.fillMaxSize().background(MiniGameSceneBase)
    ) { state ->
        val motion = ShapeMotion(rememberShapeClock(state, animate), { ambient.value }, animate)
        val sceneModifier = Modifier.slidingTurn(this).fadeInWhen(!animate)
        if (state.phase == ShapeMasterPhase.PICK) ShapePickContent(state, motion, sceneModifier)
        else ShapeDrawContent(state, motion, actions, sceneModifier)
    }
}

/** The script of the pick or of the score, started again when the line is scored. */
@Composable
private fun rememberShapeClock(state: ShapeMasterState, animate: Boolean): SceneClock = key(state.result != null) {
    val seconds = if (state.phase == ShapeMasterPhase.PICK) SHAPE_SPIN_SECONDS + SHAPE_POP_SECONDS else SHAPE_SCORED_SECONDS
    rememberSceneClock(seconds, frozen = !animate)
}

private fun ShapeMasterViewModel.actions() = ShapeActions(
    onPickShown = ::onPickShown,
    ink = InkActions(::onInkStart, ::onInkMove, ::onInkEnd, ::onInkCancel),
    onPass = ::onPass
)

@Preview(name = "ShapeMasterContent – Pick", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapeMasterContentPreview() {
    ShapeMasterContent(previewReadyState.copy(phase = ShapeMasterPhase.PICK), ShapeActions())
}

@Preview(name = "ShapeMasterContent – Dark, later turn", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeMasterContentDarkPreview() {
    ShapeMasterContent(previewLaterTurn(listOf(92, 61)), ShapeActions())
}
