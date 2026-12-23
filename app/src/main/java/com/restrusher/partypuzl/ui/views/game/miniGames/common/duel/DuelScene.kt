package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FitToHeight

private val StageHeight = 818.dp
private val BandHeight = 80.dp

/** The width a half is designed for. Wider phones centre it. */
internal val DuelStageWidth = 396.dp

/** What a [DuelScene] is made of. Each half is drawn as its own player sees it, with the band above it. */
@Immutable
internal data class DuelLayers(
    /** Behind a half, out to the edges of the screen. */
    val backdrop: @Composable BoxScope.(DuelSeat) -> Unit,
    val half: @Composable BoxScope.(DuelSeat) -> Unit,
    val band: @Composable BoxScope.() -> Unit
)

/** One phone between two players: a half each, the top one turned round, and a band between them. */
@Composable
internal fun DuelScene(layers: DuelLayers, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().background(MiniGameSceneBase)) {
        Column(Modifier.fillMaxSize()) {
            SeatBox(DuelSeat.TOP, layers.backdrop)
            SeatBox(DuelSeat.BOTTOM, layers.backdrop)
        }
        FitToHeight(StageHeight, Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), DuelStageWidth) {
            Column(Modifier.fillMaxSize()) {
                SeatBox(DuelSeat.TOP, layers.half)
                Box(Modifier.zIndex(1f).fillMaxWidth().height(BandHeight), content = layers.band)
                SeatBox(DuelSeat.BOTTOM, layers.half)
            }
        }
    }
}

@Composable
private fun ColumnScope.SeatBox(seat: DuelSeat, content: @Composable BoxScope.(DuelSeat) -> Unit) {
    val turn = if (seat == DuelSeat.TOP) Modifier.rotate(180f) else Modifier
    Box(Modifier.weight(1f).fillMaxWidth().then(turn).keptOffTheRival()) { content(seat) }
}

/** Lets a half draw past its other edges, but never over the band into the rival's half. */
private fun Modifier.keptOffTheRival(): Modifier = drawWithContent {
    val reach = size.maxDimension
    clipRect(left = -reach, top = 0f, right = size.width + reach, bottom = size.height + reach) {
        this@drawWithContent.drawContent()
    }
}

private val previewLayers = DuelLayers(
    backdrop = { DuelHalfGlow(playerTint(it.ordinal).primary) },
    half = {},
    band = { DrainingBand(running = false, seconds = 10) {} }
)

@Preview(name = "DuelScene", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun DuelScenePreview() {
    DuelScene(previewLayers)
}

@Preview(name = "DuelScene – Dark, short phone", showBackground = true, widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DuelSceneDarkPreview() {
    DuelScene(previewLayers)
}
