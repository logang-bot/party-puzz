package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.Wash
import com.restrusher.partypuzl.ui.theme.ink
import com.restrusher.partypuzl.ui.theme.wash
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberReduceMotion

/** Whether the rival has been revealed yet, and how to say it has. */
@Immutable
internal data class RivalReveal(val landed: Boolean, val onLanded: () -> Unit)

/**
 * A fresh reveal every time the intro opens. Not saveable on purpose: the game screen would hand
 * the last round's "landed" to the next one. With nobody to choose between, or reduce motion on,
 * the rival is there from the start.
 */
@Composable
internal fun rememberRivalReveal(hasChoice: Boolean): RivalReveal {
    val skipped = !hasChoice || rememberReduceMotion() || LocalInspectionMode.current
    var landed by remember { mutableStateOf(skipped) }
    return RivalReveal(landed) { landed = true }
}

/** Who plays: the challenger against the picked rival, or the whole group for everyone-plays games. */
@Composable
internal fun MiniGameMatchup(
    miniGame: MiniGame,
    challenger: Player,
    rival: Player?,
    players: List<Player>,
    reveal: RivalReveal,
    modifier: Modifier = Modifier
) {
    if (!miniGame.isGlobal && rival != null) {
        DuelMatchup(miniGame, challenger, rival, players.filter { it.id != challenger.id }, reveal, modifier)
    } else {
        GroupMatchup(challenger, players, modifier)
    }
}

@Composable
private fun DuelMatchup(
    miniGame: MiniGame,
    challenger: Player,
    rival: Player,
    candidates: List<Player>,
    reveal: RivalReveal,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(Modifier.background(MaterialTheme.colorScheme.onBackground.wash(Wash.Hairline), CircleShape).padding(3.dp)) {
                CirclePlayerAvatar(player = challenger, size = 84.dp)
            }
            Text(
                text = challenger.nickName,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        VersusDisc(miniGame, Modifier.offset(y = (-15).dp))
        RivalSlot(
            candidates = candidates,
            rival = rival,
            accent = miniGame.accent.primary,
            landed = reveal.landed,
            onLanded = reveal.onLanded,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VersusDisc(miniGame: MiniGame, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .border(6.dp, miniGame.accent.primary.copy(alpha = 0.15f), CircleShape)
            .padding(6.dp)
            .size(48.dp)
            .background(miniGame.accent.primary, CircleShape)
    ) {
        Text(text = stringResource(R.string.mini_game_versus), color = BrandInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GroupMatchup(starter: Player, players: List<Player>, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
            listOf(starter).plus(players.filter { it.id != starter.id }).forEach { player ->
                Box(Modifier.background(MaterialTheme.colorScheme.background, CircleShape).padding(2.dp)) {
                    CirclePlayerAvatar(player = player, size = 58.dp)
                }
            }
        }
        Text(
            text = stringResource(R.string.mini_game_everyone_starts, starter.nickName).uppercase(),
            style = MaterialTheme.typography.labelMedium,
            letterSpacing = 0.18.em,
            color = MaterialTheme.colorScheme.onBackground.ink(Ink.Secondary)
        )
    }
}

@Preview(name = "MiniGameMatchup – Light", showBackground = true, widthDp = 380)
@Composable
private fun MiniGameMatchupPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        MiniGameMatchup(MiniGame.TAP_WAR, introPreviewPlayers[0], introPreviewPlayers[2], introPreviewPlayers, RivalReveal(landed = true, onLanded = {}))
    }
}

@Preview(name = "MiniGameMatchup – Dark", showBackground = true, widthDp = 380, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameMatchupDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        MiniGameMatchup(MiniGame.SIMON_SAYS, introPreviewPlayers[0], null, introPreviewPlayers, RivalReveal(landed = true, onLanded = {}))
    }
}
