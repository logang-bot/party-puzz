package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomCard
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomCardLabel
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomCardPlayer
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomCardText
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomNextCard
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar

/** Who draws next, and from the second turn on, the lowest score so far: the one to stay above. */
@Composable
internal fun ShapeBottomCard(state: ShapeMasterState, modifier: Modifier = Modifier) {
    val next = state.next
    val lowest = state.lowest
    when {
        lowest != null -> LowestCard(next, lowest, modifier)
        next != null -> BottomNextCard(next, state.then, modifier)
    }
}

@Composable
private fun LowestCard(next: Player?, lowest: PlayerScore, modifier: Modifier = Modifier) {
    BottomCard(modifier) {
        if (next != null) BottomCardPlayer(next, R.string.mini_game_next_up, Modifier.weight(1f))
        else LastToDraw(lowest.percent, Modifier.weight(1f))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            BottomCardLabel(stringResource(R.string.shape_master_lowest))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CirclePlayerAvatar(player = lowest.player, size = 30.dp)
                BottomCardText(stringResource(R.string.shape_master_percent, lowest.percent))
            }
        }
    }
}

@Composable
private fun LastToDraw(percent: Int, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        BottomCardLabel(stringResource(R.string.shape_master_last))
        BottomCardText(stringResource(R.string.shape_master_stay_above, percent))
    }
}

@Preview(name = "ShapeBottomCard – Middle", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396)
@Composable
private fun ShapeBottomCardPreview() {
    ShapeBottomCard(previewLaterTurn(listOf(92, 61)), Modifier.padding(16.dp))
}

@Preview(name = "ShapeBottomCard – Dark, last", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeBottomCardDarkPreview() {
    ShapeBottomCard(previewLaterTurn(listOf(92, 61, 78, 88)), Modifier.padding(16.dp))
}
