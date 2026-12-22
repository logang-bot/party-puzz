package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.playerTint

/** The dark root of a game scene, washed with the colour of whoever's turn it is. */
@Composable
internal fun MiniGameScene(wash: Color, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        content = content,
        modifier = modifier.fillMaxSize().drawBehind {
            drawRect(MiniGameSceneBase)
            val ellipse = GlowEllipse(Offset(size.width / 2f, size.height * 0.4f), Size(size.width * 0.7f, size.height * 0.45f))
            drawEllipseGlow(wash.copy(alpha = 0.19f), ellipse, fadeStop = 0.72f)
        }
    )
}

@Preview(name = "MiniGameScene", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun MiniGameScenePreview() {
    MiniGameScene(playerTint(0).primary) {}
}

@Preview(name = "MiniGameScene – Dark", showBackground = true, widthDp = 360, heightDp = 720, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MiniGameSceneDarkPreview() {
    MiniGameScene(playerTint(1).primary) {}
}
