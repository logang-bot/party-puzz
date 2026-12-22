package com.restrusher.partypuzl.ui.views.game.miniGames.followTheSpot

import android.content.pm.ActivityInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.restrusher.partypuzl.data.local.appData.appDataSource.GamePlayersList
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameOutcome
import com.restrusher.partypuzl.ui.views.game.miniGames.results.MiniGameResultGate
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.common.BackPressToExit
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.views.game.common.MiniGameCountdownOverlay

@Composable
fun FollowTheSpotScreen(
    onGameFinished: (MiniGameOutcome) -> Unit,
    onAbortGame: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FollowTheSpotViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackPressToExit(
        warningMessage = stringResource(R.string.press_back_again_to_exit),
        onExit = onAbortGame
    )

    var skipBeat by remember { mutableStateOf(false) }
    Box(modifier = modifier.fillMaxSize()) {
        FollowTheSpotContent(
            uiState = uiState,
            onPlayer1SpotTapped = viewModel::onPlayer1SpotTapped,
            onPlayer2SpotTapped = viewModel::onPlayer2SpotTapped,
            onGameFinished = { _, _ -> skipBeat = true }
        )
        MiniGameResultGate(
            ended = uiState.hasEnded,
            spec = { uiState.resultSpec(GamePlayersList.PlayersList) },
            onContinue = { onGameFinished(uiState.outcome()) },
            skipBeat = skipBeat
        )
    }
}

@Composable
internal fun FollowTheSpotContent(
    uiState: FollowTheSpotState,
    onPlayer1SpotTapped: () -> Unit,
    onPlayer2SpotTapped: () -> Unit,
    onGameFinished: (player1Score: Int, player2Score: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val contentBlur by animateDpAsState(
        targetValue = if (uiState.isCountingDown) 16.dp else 0.dp,
        animationSpec = tween(durationMillis = 400),
        label = "contentBlur"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .blur(contentBlur)
        ) {
            SpotBoard(
                spotNormX = uiState.player2SpotNormX,
                spotNormY = uiState.player2SpotNormY,
                isActive = uiState.isGameRunning,
                dividerEdge = DividerEdge.Bottom,
                onSpotTapped = onPlayer2SpotTapped,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            GameDivider(
                player1 = uiState.player1,
                player2 = uiState.player2,
                player1Score = uiState.player1Score,
                player2Score = uiState.player2Score,
                timeRemaining = uiState.timeRemaining,
                totalDuration = uiState.totalDuration,
                isGameRunning = uiState.isGameRunning,
                onExitTapped = { onGameFinished(uiState.player1Score, uiState.player2Score) }
            )
            SpotBoard(
                spotNormX = uiState.player1SpotNormX,
                spotNormY = uiState.player1SpotNormY,
                isActive = uiState.isGameRunning,
                dividerEdge = DividerEdge.Top,
                onSpotTapped = onPlayer1SpotTapped,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
        }

        AnimatedVisibility(
            visible = uiState.isCountingDown,
            modifier = Modifier.fillMaxSize(),
            enter = fadeIn(tween(400)),
            exit = fadeOut(tween(400))
        ) {
            MiniGameCountdownOverlay(
                countdownValue = uiState.countdownValue,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private val previewPlayer1 = Player(id = 1, nickName = "Alice", gender = Gender.Female, interestedIn = InterestedIn.Man)
private val previewPlayer2 = Player(id = 2, nickName = "Bob", gender = Gender.Male, interestedIn = InterestedIn.Woman)

@Preview(
    name = "Screen – countdown",
    showBackground = true,
    device = "spec:width=360dp,height=800dp,dpi=420,orientation=portrait"
)
@Composable
private fun FollowTheSpotContentCountdownPreview() {
    PartyPuzlTheme {
        FollowTheSpotContent(
            uiState = FollowTheSpotState(
                player1 = previewPlayer1,
                player2 = previewPlayer2,
                isCountingDown = true,
                countdownValue = 2
            ),
            onPlayer1SpotTapped = {},
            onPlayer2SpotTapped = {},
            onGameFinished = { _, _ -> }
        )
    }
}

@Preview(
    name = "Screen – go",
    showBackground = true,
    device = "spec:width=360dp,height=800dp,dpi=420,orientation=portrait"
)
@Composable
private fun FollowTheSpotContentGoPreview() {
    PartyPuzlTheme {
        FollowTheSpotContent(
            uiState = FollowTheSpotState(
                player1 = previewPlayer1,
                player2 = previewPlayer2,
                isCountingDown = true,
                countdownValue = 0
            ),
            onPlayer1SpotTapped = {},
            onPlayer2SpotTapped = {},
            onGameFinished = { _, _ -> }
        )
    }
}

@Preview(
    name = "Screen – game running",
    showBackground = true,
    device = "spec:width=360dp,height=800dp,dpi=420,orientation=portrait"
)
@Composable
private fun FollowTheSpotContentRunningPreview() {
    PartyPuzlTheme {
        FollowTheSpotContent(
            uiState = FollowTheSpotState(
                player1 = previewPlayer1,
                player2 = previewPlayer2,
                player1Score = 3,
                player2Score = 5,
                timeRemaining = 8,
                player1SpotNormX = 0.3f,
                player1SpotNormY = 0.6f,
                player2SpotNormX = 0.7f,
                player2SpotNormY = 0.35f,
                isGameRunning = true
            ),
            onPlayer1SpotTapped = {},
            onPlayer2SpotTapped = {},
            onGameFinished = { _, _ -> }
        )
    }
}

@Preview(
    name = "Screen – game over",
    showBackground = true,
    device = "spec:width=360dp,height=800dp,dpi=420,orientation=portrait"
)
@Composable
private fun FollowTheSpotContentFinishedPreview() {
    PartyPuzlTheme {
        FollowTheSpotContent(
            uiState = FollowTheSpotState(
                player1 = previewPlayer1,
                player2 = previewPlayer2,
                player1Score = 7,
                player2Score = 4,
                timeRemaining = 0,
                isGameRunning = false
            ),
            onPlayer1SpotTapped = {},
            onPlayer2SpotTapped = {},
            onGameFinished = { _, _ -> }
        )
    }
}
