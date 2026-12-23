package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.ShapeWarningText
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChip
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChipValue
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneHud
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** One player's turn. Ready, drawing and scored share the same layout, so nothing jumps between them. */
@Composable
internal fun ShapeDrawContent(state: ShapeMasterState, motion: ShapeMotion, actions: ShapeActions, modifier: Modifier = Modifier) {
    val player = state.currentPlayer ?: return
    val tint = playerTint(state.currentIndex)
    ShapeScene(ShapeGlow(tint.primary, tint.secondary), modifier) {
        ShapeBoard(state, tint, motion)
        SceneHud {
            SceneChip(
                label = stringResource(R.string.shape_master_player),
                trailing = { SceneChipValue(stringResource(R.string.shape_master_turn, state.turn + 1, state.players.size)) }
            )
        }
        ShapeDrawHeader(player, state.shape, tint, motion.seconds, Modifier.offset(y = 64.dp))
        val result = state.result
        if (result == null) {
            DrawHint(state, Modifier.align(Alignment.TopCenter).offset(y = 630.dp))
            ShapeBottomCard(state, Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 20.dp))
            ShapeDrawPad(actions.ink)
        } else {
            ShapeScoredOverlay(result.percent, tint.primary, state.next, motion.clock, actions.onPass)
        }
    }
}

@Composable
private fun DrawHint(state: ShapeMasterState, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(state.hintRes()).uppercase(),
        style = TextStyle(
            fontFamily = bodyFontFamily,
            fontSize = 12.sp,
            letterSpacing = 0.22.em,
            textAlign = TextAlign.Center,
            color = if (state.problem == null) MiniGameSceneInkSoft else ShapeWarningText
        ),
        modifier = modifier.padding(horizontal = 16.dp).semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun ShapeDrawPreviewOf(state: ShapeMasterState, animate: Boolean = true) {
    ShapeDrawContent(state, ShapeMotion(rememberSceneClock(SHAPE_SCORED_SECONDS, frozen = true), { 0.3f }, animate), ShapeActions())
}

@Preview(name = "ShapeDrawContent – Ready", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapeDrawContentPreview() {
    ShapeDrawPreviewOf(previewReadyState)
}

@Preview(name = "ShapeDrawContent – Dark, drawing", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeDrawContentDarkPreview() {
    ShapeDrawPreviewOf(previewDrawingState)
}

@Preview(name = "ShapeDrawContent – Scored high", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapeDrawContentHighPreview() {
    ShapeDrawPreviewOf(previewScoredState(0.02f))
}

@Preview(name = "ShapeDrawContent – Scored low, short phone", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun ShapeDrawContentLowPreview() {
    ShapeDrawPreviewOf(previewScoredState(0.25f), animate = false)
}

@Preview(name = "ShapeDrawContent – Last player, try again", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapeDrawContentLastPreview() {
    ShapeDrawPreviewOf(previewLaterTurn(listOf(92, 61, 78, 88)).copy(problem = InkProblem.MISSED_DOT))
}
