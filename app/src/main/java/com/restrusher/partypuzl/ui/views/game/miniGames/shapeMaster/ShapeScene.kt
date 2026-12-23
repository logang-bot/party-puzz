package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.ShapeStarTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FitToHeight
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow

private val StageHeight = 818.dp
private val StageWidth = 396.dp

/** The dot's height on the stage, where the whole drawing is centred. */
internal val ShapeDotY = 398.dp

/** What moves a scene: the script of the current [clock], endless [seconds] for loops, and whether to [animate] at all. */
@Immutable
internal data class ShapeMotion(val clock: SceneClock, val seconds: () -> Float, val animate: Boolean)

/** The two colours a scene is lit with: [main] from [height] (0..1 down the screen), [below] from under the bottom edge. */
@Immutable
internal data class ShapeGlow(val main: Color, val below: Color, val height: Float = 0.49f)

/** The dark root of every Shape Master scene. [content] is laid out on a stage of the design's size. */
@Composable
internal fun ShapeScene(glow: ShapeGlow, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().drawBehind { drawShapeGlow(glow) }) {
        FitToHeight(StageHeight, Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), StageWidth, content)
    }
}

private fun DrawScope.drawShapeGlow(glow: ShapeGlow) {
    drawRect(MiniGameSceneBase)
    val main = GlowEllipse(Offset(size.width / 2f, size.height * glow.height), Size(size.width * 0.82f, size.height * 0.46f))
    val below = GlowEllipse(Offset(size.width / 2f, size.height * 1.06f), Size(size.width * 1.2f, size.height * 0.34f))
    drawEllipseGlow(glow.main.copy(alpha = 0.3f), main, fadeStop = 0.78f)
    drawEllipseGlow(glow.below.copy(alpha = 0.25f), below, fadeStop = 0.72f)
}

@Preview(name = "ShapeScene", showBackground = true, widthDp = 396, heightDp = 862)
@Composable
private fun ShapeScenePreview() {
    ShapeScene(ShapeGlow(playerTint(0).primary, playerTint(0).secondary)) {}
}

@Preview(name = "ShapeScene – Dark, pick", showBackground = true, widthDp = 396, heightDp = 862, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeSceneDarkPreview() {
    ShapeScene(ShapeGlow(ShapeStarTint.secondary, ShapeStarTint.secondary, height = 0.4f)) {}
}
