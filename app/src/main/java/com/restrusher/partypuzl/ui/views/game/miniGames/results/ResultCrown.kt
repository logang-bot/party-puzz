package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.CrownBand
import com.restrusher.partypuzl.ui.theme.CrownGem
import com.restrusher.partypuzl.ui.theme.CrownGold
import com.restrusher.partypuzl.ui.theme.CrownOutline
import com.restrusher.partypuzl.ui.theme.CrownPearl
import com.restrusher.partypuzl.ui.theme.RainCloudBody
import com.restrusher.partypuzl.ui.theme.RainCloudOutline
import com.restrusher.partypuzl.ui.theme.RainCloudShine
import com.restrusher.partypuzl.ui.theme.RainDrop
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds

private val crownBody = PathParser().parsePathString("M10 62 L4 20 L28 38 L50 6 L72 38 L96 20 L90 62 Z").toPath()
private val crownBand = PathParser().parsePathString("M12 50 L88 50 L90 62 L10 62 Z").toPath()
private val cloudBody = PathParser().parsePathString("M26 56 a20 20 0 0 1 0 -38 a26 26 0 0 1 48 -4 a22 22 0 0 1 14 42 Z").toPath()
private val cloudShine = PathParser().parsePathString("M24 48 a12 12 0 0 1 2 -22").toPath()

/** The winner's gold crown, drawn in a 100 × 72 box with a warm glow behind it. */
@Composable
internal fun ResultCrown(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(104.dp, 75.dp)) {
        drawCircle(
            Brush.radialGradient(0f to Color(0xBFFFC846), 1f to Color.Transparent, radius = size.width * 0.7f),
            radius = size.width * 0.7f,
        )
        scale(size.width / 100f, pivot = Offset.Zero) { drawCrown() }
    }
}

private fun DrawScope.drawCrown() {
    val outline = Stroke(width = 5f, join = StrokeJoin.Round)
    drawPath(crownBody, CrownGold)
    drawPath(crownBody, CrownOutline, style = outline)
    drawPath(crownBand, CrownBand)
    listOf(Offset(4f, 19f) to 6f, Offset(96f, 19f) to 6f, Offset(50f, 6f) to 6.5f).forEach { (center, radius) ->
        drawCircle(CrownPearl, radius, center)
        drawCircle(CrownOutline, radius, center, style = Stroke(4f))
    }
    drawCircle(CrownGem, 5.5f, Offset(50f, 51f))
}

/** The loser's rain cloud, drawn in a 112 × 62 box, with drops falling from it while [animate] is on. */
@Composable
internal fun RainCloud(modifier: Modifier = Modifier, animate: Boolean = true) {
    val seconds by rememberAmbientSeconds(animate)
    val drops = remember { listOf(22f, 44f, 66f, 88f) }
    Canvas(modifier = modifier.size(112.dp, 62.dp)) {
        scale(size.width / 112f, pivot = Offset.Zero) {
            if (animate) drops.forEachIndexed { index, x -> drawDrop(x, loopPhase(seconds, 0.9f, offset = index * 0.27f)) }
            drawPath(cloudBody, RainCloudBody)
            drawPath(cloudBody, RainCloudOutline, style = Stroke(5f, join = StrokeJoin.Round))
            drawPath(cloudShine, RainCloudShine, style = Stroke(4f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawDrop(x: Float, phase: Float) {
    val alpha = keyframes(phase, 0f to 0f, 0.15f to 0.8f, 1f to 0f)
    drawRoundRect(RainDrop.copy(alpha = alpha), Offset(x, 50f + phase * 74f), Size(3f, 12f), CornerRadius(3f))
}

@Preview(name = "ResultCrown", showBackground = true, backgroundColor = 0xFF0D1A2B)
@Composable
private fun ResultCrownPreview() {
    ResultCrown()
}

@Preview(name = "ResultCrown – Dark", showBackground = true, backgroundColor = 0xFF0B1020, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultCrownDarkPreview() {
    ResultCrown()
}

@Preview(name = "RainCloud", showBackground = true, backgroundColor = 0xFF0D1A2B)
@Composable
private fun RainCloudPreview() {
    RainCloud(animate = false)
}

@Preview(name = "RainCloud – Dark", showBackground = true, backgroundColor = 0xFF0B1020, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RainCloudDarkPreview() {
    RainCloud(animate = false)
}
