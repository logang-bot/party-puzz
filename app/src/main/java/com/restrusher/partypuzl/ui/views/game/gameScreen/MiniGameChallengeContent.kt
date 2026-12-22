package com.restrusher.partypuzl.ui.views.game.gameScreen

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PageBackground
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.MiniGameIntroContent
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

/**
 * The challenge card for a mini-game deal: the intro. The game itself, and its results screen,
 * run on their own route; the outcome is settled as soon as the route returns. Coming back from
 * the game the intro stays hidden, so it can't flash up before the outcome lands; it stays put
 * while the game route slides in over it.
 */
@Composable
internal fun MiniGameChallengeContent(
    uiState: GameScreenState,
    onStarted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val miniGame = uiState.miniGame ?: return
    val challenger = uiState.selectedPlayer ?: return
    val isBackFromGame = remember { uiState.isMiniGamePlaying }
    if (isBackFromGame || uiState.miniGameResult != null) return
    MiniGameIntroContent(
        miniGame = miniGame,
        roundNumber = uiState.roundNumber,
        challenger = challenger,
        rival = uiState.miniGameOpponent,
        players = uiState.players,
        onStart = onStarted,
        modifier = modifier
    )
}

private val previewState = GameScreenState(
    selectedPlayer = introPreviewPlayers[0],
    miniGameOpponent = introPreviewPlayers[1],
    players = introPreviewPlayers,
    miniGame = MiniGame.FOLLOW_THE_SPOT
)

@Preview(name = "MiniGameChallengeContent", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun MiniGameChallengeContentPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        MiniGameChallengeContent(
            uiState = previewState,
            onStarted = {},
            modifier = Modifier.fillMaxSize().appBackground(PageBackground.MiniGameIntro(MiniGame.FOLLOW_THE_SPOT.accent.primary))
        )
    }
}

@Preview(name = "MiniGameChallengeContent – Dark", showBackground = true, widthDp = 360, heightDp = 720, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameChallengeContentDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        MiniGameChallengeContent(
            uiState = previewState.copy(miniGame = MiniGame.SIMON_SAYS),
            onStarted = {},
            modifier = Modifier.fillMaxSize().appBackground(PageBackground.MiniGameIntro(MiniGame.SIMON_SAYS.accent.primary))
        )
    }
}
