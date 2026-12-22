package com.restrusher.partypuzl.ui.views.game.gameScreen

import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.camera.InAppCameraDialog
import com.restrusher.partypuzl.ui.common.LockScreenOrientation
import com.restrusher.partypuzl.ui.common.ads.rememberGameSessionExit
import com.restrusher.partypuzl.ui.common.hasCameraPermission
import kotlinx.coroutines.flow.filterNotNull

private const val KEY_MINI_GAME_ABORTED = "mini_game_aborted"
private const val PLAYER_RAIL_HEIGHT_DP = 72

@Composable
fun GameScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMiniGame: (MiniGameDuel) -> Unit,
    onNavigateToGlobalMiniGame: (miniGame: MiniGame, starterName: String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GameScreenViewModel = hiltViewModel()
) {
    LockScreenOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    val context = LocalContext.current
    val backStackEntry = LocalViewModelStoreOwner.current as? NavBackStackEntry
    LaunchedEffect(backStackEntry) {
        backStackEntry?.savedStateHandle?.miniGameOutcomes()?.collect(viewModel::onMiniGameOutcome)
    }
    LaunchedEffect(backStackEntry) {
        val handle = backStackEntry?.savedStateHandle ?: return@LaunchedEffect
        handle.getStateFlow<Boolean?>(KEY_MINI_GAME_ABORTED, null).filterNotNull().collect {
            handle.remove<Boolean>(KEY_MINI_GAME_ABORTED)
            viewModel.onMiniGameAborted()
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val gameBackground = rememberGameBackground(uiState)

    var isCameraOpen by remember { mutableStateOf(false) }

    var showExitDialog by remember { mutableStateOf(false) }
    // null = all dares; non-null = only that player's dares
    var daresSheetPlayer: Player? by remember { mutableStateOf(null) }
    var showDaresSheet by remember { mutableStateOf(false) }

    val exitGameSession = rememberGameSessionExit(onNavigateBack)
    BackHandler { showExitDialog = true }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(text = stringResource(id = R.string.exit_game_title)) },
            text = { Text(text = stringResource(id = R.string.exit_game_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    exitGameSession()
                }) { Text(text = stringResource(id = R.string.yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(text = stringResource(id = R.string.no))
                }
            }
        )
    }

    if (showDaresSheet) {
        StickyDaresBottomSheet(
            activeDares = uiState.activeStickyDares,
            filterPlayer = daresSheetPlayer,
            onDismiss = {
                showDaresSheet = false
                daresSheetPlayer = null
            },
            onCancelDare = viewModel::cancelStickyDare
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedGameBackground(gameBackground)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                IconButton(
                    onClick = { showExitDialog = true },
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_door_back),
                        contentDescription = stringResource(id = R.string.exit_game_title),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                StickyDarePill(
                    activeDares = uiState.activeStickyDares,
                    onClick = {
                        daresSheetPlayer = null
                        showDaresSheet = true
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        // leaves room for the exit button on either side of the centred pill
                        .padding(horizontal = 52.dp)
                )
            }

            GameDealSection(
                uiState = uiState,
                onPlayerPickFinished = viewModel::onPlayerPickFinished,
                onDealPromoted = viewModel::onDealPromoted,
                onDealChosen = viewModel::onDealChosen,
                onSurpriseRequested = viewModel::onSurpriseRequested,
                onSurpriseSettled = viewModel::onSurpriseSettled,
                onChallengeDismissed = viewModel::onChallengeDismissed,
                onTruthOrDareSkipped = viewModel::onTruthOrDareSkipped,
                onStickyDareSkipped = viewModel::onStickyDareSkipped,
                onQuizAnswered = viewModel::onQuizAnswered,
                onMiniGameStarted = {
                    val miniGame = uiState.miniGame
                    val challenger = uiState.selectedPlayer
                    val rival = uiState.miniGameOpponent
                    if (miniGame != null) viewModel.onMiniGameStarted()
                    when {
                        miniGame == null -> Unit
                        miniGame.isGlobal -> onNavigateToGlobalMiniGame(miniGame, challenger?.nickName)
                        challenger != null && rival != null ->
                            onNavigateToMiniGame(MiniGameDuel(miniGame, challenger, rival, uiState.isModeActive))
                    }
                },
                onModeEventDismissed = viewModel::onModeEventDismissed,
                onGiveDrinksTargetSelected = viewModel::onGiveDrinksTargetSelected,
                onCameraRequested = {
                    if (hasCameraPermission(context)) isCameraOpen = true
                    else viewModel.onCameraRequestDismissed()
                },
                onCameraRequestDismissed = viewModel::onCameraRequestDismissed,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            PlayersListRow(
                players = uiState.players,
                selectedPlayer = uiState.revealedPlayer,
                activeStickyDares = uiState.activeStickyDares,
                onPlayerTapped = { player ->
                    daresSheetPlayer = player
                    showDaresSheet = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(PLAYER_RAIL_HEIGHT_DP.dp)
            )
        }
    }

    if (isCameraOpen) {
        InAppCameraDialog(
            onCaptured = { uri ->
                isCameraOpen = false
                viewModel.onPhotoCaptured(uri)
            },
            onDismiss = {
                isCameraOpen = false
                viewModel.onCameraRequestDismissed()
            }
        )
    }
}
