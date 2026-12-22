package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.miniGames.common.Dimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShapeMascot
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.MiniGameArt

private val DeadArt = Dimming(saturation = 0f, brightness = 0.75f)

/** The game's own picture beside the hero; greyed out when [dead]. */
@Composable
internal fun ResultPropArt(prop: ResultProp, dead: Boolean, modifier: Modifier = Modifier, size: Dp = 98.dp) {
    when (prop) {
        is ResultProp.Shape -> ShapeMascot(shape = prop.shape, size = size, dead = dead, modifier = modifier)
        is ResultProp.Art -> Box(modifier = if (dead) modifier.dimmed(DeadArt) else modifier) {
            MiniGameArt(miniGame = prop.miniGame, size = size * 0.94f)
        }
    }
}

@Preview(name = "ResultPropArt", showBackground = true, backgroundColor = 0xFF0D1A2B)
@Composable
private fun ResultPropArtPreview() {
    Row {
        ResultPropArt(ResultProp.Art(MiniGame.TAP_WAR), dead = false)
        ResultPropArt(ResultProp.Shape(MiniGameShape.CIRCLE), dead = false)
    }
}

@Preview(name = "ResultPropArt – Dark", showBackground = true, backgroundColor = 0xFF0B1020, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultPropArtDarkPreview() {
    Row {
        ResultPropArt(ResultProp.Art(MiniGame.SIMON_SAYS), dead = true)
        ResultPropArt(ResultProp.Shape(MiniGameShape.CIRCLE), dead = true)
    }
}
