package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.BottomNextCard
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowPill
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChip
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneChipValue
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneHud
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private const val PICK_GLOW_HEIGHT = 0.4f

/** A light runs round the eight shapes and stops on the one everyone draws. The shape is already chosen: the spin is only for show. */
@Composable
internal fun ShapePickContent(state: ShapeMasterState, motion: ShapeMotion, modifier: Modifier = Modifier) {
    val clock = motion.clock
    val lit by remember(clock, state.shape) { derivedStateOf { litShape(clock.seconds, state.shape) } }
    val landed by remember(clock) { derivedStateOf { clock.seconds >= SHAPE_SPIN_SECONDS } }
    ShapeScene(ShapeGlow(lit.tint.secondary, lit.tint.secondary, PICK_GLOW_HEIGHT), modifier) {
        SceneHud {
            SceneChip(stringResource(R.string.shape_master_players), trailing = { SceneChipValue(state.players.size.toString()) })
        }
        ShapePickWheel(lit, landed, motion, Modifier.align(Alignment.TopCenter).offset(y = 132.dp))
        if (landed) {
            ShapeName(state.shape, Modifier.align(Alignment.TopCenter).offset(y = 552.dp).riseIn(clock, SHAPE_SPIN_SECONDS))
            GlowPill(
                text = stringResource(R.string.shape_master_everyone),
                iconRes = R.drawable.ic_group,
                color = state.shape.tint.primary,
                modifier = Modifier.align(Alignment.TopCenter).offset(y = 640.dp).riseIn(clock, SHAPE_SPIN_SECONDS)
            )
        } else {
            Text(
                text = stringResource(R.string.shape_master_which),
                style = TextStyle(fontFamily = displayFontFamily, fontSize = 40.sp, lineHeight = 1.em, color = MiniGameSceneInkSoft),
                modifier = Modifier.align(Alignment.TopCenter).offset(y = 556.dp)
            )
        }
        state.currentPlayer?.let { first ->
            BottomNextCard(
                next = first,
                then = state.drawOrder.drop(1).take(4),
                labelRes = R.string.mini_game_first_up,
                modifier = Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun ShapeName(shape: MiniGameShape, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(shape.nameRes()),
        style = TextStyle(
            fontFamily = displayFontFamily,
            fontSize = 66.sp,
            lineHeight = 1.1.em,
            color = Color.White,
            shadow = Shadow(shape.tint.secondary, blurRadius = 56f)
        ),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
}

@Composable
private fun ShapePickPreviewAt(seconds: Float) {
    ShapePickContent(ShapeMasterState(players = introPreviewPlayers), ShapeMotion(rememberSceneClock(seconds, frozen = true), { 0f }, animate = true))
}

@Preview(name = "ShapePickContent – Spinning", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapePickContentPreview() {
    ShapePickPreviewAt(1.05f)
}

@Preview(name = "ShapePickContent – Dark, landed", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapePickContentDarkPreview() {
    ShapePickPreviewAt(3f)
}

@Preview(name = "ShapePickContent – Landed, short phone", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun ShapePickContentShortPreview() {
    ShapePickPreviewAt(3f)
}
