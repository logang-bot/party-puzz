package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInk
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkMuted
import com.restrusher.partypuzl.ui.theme.MiniGameSceneLine
import com.restrusher.partypuzl.ui.theme.MiniGameSceneRaised
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private val CardShape = RoundedCornerShape(20.dp)

/** Who the phone goes to [next], and the few players after them. */
@Composable
internal fun BottomNextCard(
    next: Player,
    then: List<Player>,
    modifier: Modifier = Modifier,
    @StringRes labelRes: Int = R.string.mini_game_next_up
) {
    BottomCard(modifier) {
        BottomCardPlayer(next, labelRes, Modifier.weight(1f))
        if (then.isNotEmpty()) ThenStack(then)
    }
}

/** The dark card along the bottom of a game scene. */
@Composable
internal fun BottomCard(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(
        content = content,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(78.dp)
            .background(MiniGameSceneBase.copy(alpha = 0.82f), CardShape)
            .border(1.dp, MiniGameSceneLine, CardShape)
            .padding(horizontal = 16.dp)
    )
}

@Composable
internal fun BottomCardPlayer(player: Player, @StringRes labelRes: Int, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = modifier) {
        BottomCardLabel(stringResource(labelRes))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CirclePlayerAvatar(player = player, size = 40.dp)
            BottomCardText(player.nickName)
        }
    }
}

@Composable
internal fun BottomCardText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = TextStyle(fontFamily = displayFontFamily, fontSize = 20.sp, color = MiniGameSceneInk),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
internal fun BottomCardLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = TextStyle(fontFamily = bodyFontFamily, fontSize = 10.5.sp, lineHeight = 1.2.em, letterSpacing = 0.2.em, color = MiniGameSceneInkMuted),
        modifier = modifier
    )
}

@Composable
private fun ThenStack(players: List<Player>, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        BottomCardLabel(stringResource(R.string.mini_game_then))
        Row(horizontalArrangement = Arrangement.spacedBy((-13).dp)) {
            players.forEach { player ->
                CirclePlayerAvatar(player = player, size = 32.dp, modifier = Modifier.background(MiniGameSceneRaised, CircleShape).padding(2.dp))
            }
        }
    }
}

@Preview(name = "BottomNextCard", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 400)
@Composable
private fun BottomNextCardPreview() {
    BottomNextCard(introPreviewPlayers[1], introPreviewPlayers.drop(2), Modifier.padding(16.dp))
}

@Preview(name = "BottomNextCard – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BottomNextCardDarkPreview() {
    BottomNextCard(introPreviewPlayers[1], emptyList(), Modifier.padding(16.dp))
}
