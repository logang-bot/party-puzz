package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FitToHeight

/** Where the potato sits beside the holder. The toss leaves from here and the explosion bursts from here. */
internal val PotatoWidth = 128.dp
internal val PotatoHeight = 108.dp
internal val PotatoFromCentre = 88.dp
internal val PotatoCentreY = 408.dp

private val StageHeight = 790.dp

/** The area between the system bars that every Hot Potato scene is laid out in, so they line up. */
@Composable
internal fun PotatoStage(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    FitToHeight(StageHeight, modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), content = content)
}

/** Puts the potato, or anything [width] × [height] centred on it, in its place on a [PotatoStage]. */
@Composable
internal fun BoxScope.PotatoSpot(modifier: Modifier = Modifier, width: Dp = PotatoWidth, height: Dp = PotatoHeight, content: @Composable BoxScope.() -> Unit) {
    Box(
        content = content,
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .offset(x = PotatoFromCentre, y = PotatoCentreY - height / 2)
            .size(width, height)
            .then(modifier)
    )
}

@Preview(name = "PotatoStage", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 860)
@Composable
private fun PotatoStagePreview() {
    PotatoStage { PotatoSpot { HotPotatoArt(PotatoCondition(0.18f), { 0f }) } }
}

@Preview(name = "PotatoStage – Dark, short phone", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PotatoStageDarkPreview() {
    PotatoStage { PotatoSpot { HotPotatoArt(PotatoCondition(0.92f), { 0f }) } }
}
