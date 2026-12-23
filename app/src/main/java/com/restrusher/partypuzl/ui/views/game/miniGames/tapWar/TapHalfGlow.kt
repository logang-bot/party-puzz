package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow

/** How brightly a half is lit, 0..1: full when its player is about to win, faint when about to lose. */
internal fun glowStrength(lead: Float): Float = (0.5f + lead * 0.85f).coerceIn(0f, 1f)

/** Behind a half, out to the screen's edges: its player's colour from below and a bright frame. */
@Composable
internal fun TapHalfBackdrop(color: Color, strength: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        drawGlowFromBelow(color, 0.15f + strength * 0.85f)
        drawFrame(color, 0.25f + strength * 0.75f)
    }
}

private fun DrawScope.drawGlowFromBelow(color: Color, alpha: Float) {
    val stops = arrayOf(
        0f to color.copy(alpha = 0.69f * alpha),
        0.55f to color.copy(alpha = 0.25f * alpha),
        0.85f to color.copy(alpha = 0f)
    )
    drawEllipseGlow(stops, GlowEllipse(Offset(size.width / 2f, size.height * 1.08f), Size(size.width * 1.1f, size.height * 0.78f)))
}

private fun DrawScope.drawFrame(color: Color, alpha: Float) {
    val glow = listOf(color.copy(alpha = 0.2f * alpha), color.copy(alpha = 0f))
    val reach = 13.dp.toPx()
    val line = 2.dp.toPx()
    drawRect(Brush.horizontalGradient(glow, 0f, reach), size = Size(reach, size.height))
    drawRect(Brush.horizontalGradient(glow, size.width, size.width - reach), Offset(size.width - reach, 0f), Size(reach, size.height))
    drawRect(Brush.verticalGradient(glow, size.height, size.height - reach), Offset(0f, size.height - reach), Size(size.width, reach))
    drawRect(color.copy(alpha = alpha), Offset(line / 2f, line / 2f), Size(size.width - line, size.height - line), style = Stroke(line))
}

/** The player's colour glowing against the band. It reaches further as they lead. */
@Composable
internal fun TapBandGlow(color: Color, strength: Float, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val height = 130.dp.toPx() * (0.3f + strength * 0.7f)
        val alpha = 0.2f + strength * 0.8f
        val glow = Brush.verticalGradient(
            0f to color.copy(alpha = 0.82f * alpha),
            0.38f to color.copy(alpha = 0.3f * alpha),
            1f to color.copy(alpha = 0f),
            startY = 0f,
            endY = height
        )
        drawRect(glow, size = Size(size.width, height))
    }
}

@Preview(name = "TapHalfGlow – ahead", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun TapHalfGlowPreview() {
    TapHalfBackdrop(playerTint(0).primary, strength = 1f)
    TapBandGlow(playerTint(0).primary, strength = 1f)
}

@Preview(name = "TapHalfGlow – Dark, behind", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapHalfGlowDarkPreview() {
    TapHalfBackdrop(playerTint(1).primary, strength = 0.1f)
    TapBandGlow(playerTint(1).primary, strength = 0.1f)
}
