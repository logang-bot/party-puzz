package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShapeMascot

/** The picture that tells the mini-games apart on the intro and the results screens. */
@Composable
internal fun MiniGameArt(
    miniGame: MiniGame,
    modifier: Modifier = Modifier,
    size: Dp = 140.dp
) {
    if (miniGame == MiniGame.CIRCLE_MASTER) {
        ShapeCluster(size = size, modifier = modifier)
        return
    }
    Canvas(modifier = modifier.size(size)) {
        when (miniGame) {
            MiniGame.TAP_WAR -> drawTapWarArt(miniGame.accent)
            MiniGame.FOLLOW_THE_SPOT -> drawFollowTheSpotArt(miniGame.accent)
            MiniGame.SIMON_SAYS -> drawSimonArt()
            MiniGame.HOT_POTATO -> drawPotatoArt(miniGame.accent)
            MiniGame.CIRCLE_MASTER -> Unit
        }
    }
}

private data class ClusterShape(val shape: MiniGameShape, val x: Float, val y: Float, val scale: Float, val tilt: Float)

private val clusterShapes = listOf(
    ClusterShape(MiniGameShape.HEART, 0f, 0.02f, 0.3f, -14f),
    ClusterShape(MiniGameShape.CIRCLE, 0.72f, 0f, 0.27f, 0f),
    ClusterShape(MiniGameShape.TRIANGLE, 0.74f, 0.72f, 0.29f, 12f),
    ClusterShape(MiniGameShape.SQUARE, -0.01f, 0.74f, 0.27f, -10f),
)

@Composable
private fun ShapeCluster(size: Dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size)) {
        clusterShapes.forEach { c ->
            ShapeMascot(
                shape = c.shape,
                size = size * c.scale,
                glow = false,
                modifier = Modifier.offset(size * c.x, size * c.y).rotate(c.tilt)
            )
        }
        ShapeMascot(
            shape = MiniGameShape.STAR,
            size = size * 0.74f,
            modifier = Modifier.offset(size * 0.13f, size * 0.12f)
        )
    }
}

@Preview(name = "MiniGameArt – Light", showBackground = true)
@Composable
private fun MiniGameArtPreview() {
    MiniGameArtRow()
}

@Preview(name = "MiniGameArt – Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameArtDarkPreview() {
    MiniGameArtRow()
}

@Composable
private fun MiniGameArtRow() {
    Row(modifier = Modifier.background(MiniGameSceneBase)) {
        MiniGame.entries.forEach { MiniGameArt(miniGame = it, size = 72.dp) }
    }
}
