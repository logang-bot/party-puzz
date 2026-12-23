package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PageBackground
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.AccentPillButton

/**
 * The screen before every mini-game: what it is, who plays, and one Start button.
 * For 1 vs 1 games [rival] is the opponent the game picked, and Start waits until they are revealed.
 */
@Composable
internal fun MiniGameIntroContent(
    miniGame: MiniGame,
    roundNumber: Int,
    challenger: Player,
    rival: Player?,
    players: List<Player>,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reveal = rememberRivalReveal(hasChoice = !miniGame.isGlobal && rival != null && players.size > 2)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .padding(top = 12.dp, bottom = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.mini_game_intro_round, roundNumber).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 0.2.em,
            color = MaterialTheme.colorScheme.onBackground.ink(Ink.Secondary)
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically),
            modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = 12.dp)
        ) {
            MiniGameIntroHero(miniGame)
            HowItWorksToggle(summary = stringResource(miniGame.summaryRes), modifier = Modifier.padding(horizontal = 28.dp))
            MiniGameMatchup(miniGame, challenger, rival, players, reveal, Modifier.padding(horizontal = 20.dp))
        }
        AccentPillButton(
            text = stringResource(R.string.start),
            color = miniGame.accent.primary,
            onClick = onStart,
            enabled = reveal.landed,
            leadingIconRes = R.drawable.ic_play_arrow,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
    }
}

@Preview(name = "MiniGameIntroContent – Light", showBackground = true, widthDp = 400, heightDp = 860)
@Composable
private fun MiniGameIntroContentPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        MiniGameIntroContent(
            MiniGame.TAP_WAR, 7, introPreviewPlayers[0], introPreviewPlayers[2], introPreviewPlayers, {},
            Modifier.appBackground(PageBackground.MiniGameIntro(MiniGame.TAP_WAR.accent.primary))
        )
    }
}

@Preview(name = "MiniGameIntroContent – Dark", showBackground = true, widthDp = 400, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameIntroContentDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        MiniGameIntroContent(
            MiniGame.SIMON_SAYS, 3, introPreviewPlayers[0], null, introPreviewPlayers, {},
            Modifier.appBackground(PageBackground.MiniGameIntro(MiniGame.SIMON_SAYS.accent.primary))
        )
    }
}
