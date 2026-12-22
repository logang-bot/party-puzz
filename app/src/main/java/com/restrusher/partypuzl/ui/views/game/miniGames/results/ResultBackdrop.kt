package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.ResultWinTone
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import kotlin.math.abs
import kotlin.math.sin

private const val CONFETTI_PIECES = 26

/** The results scene behind everything: the tone's base, a glow up top, one rising from the floor, and confetti on a win. */
@Composable
internal fun ResultBackdrop(colors: BackdropColors, modifier: Modifier = Modifier, animate: Boolean = true) {
    val seconds by rememberAmbientSeconds(animate)
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(colors.base)
        drawEllipseGlow(colors.top.copy(alpha = 0.4f), GlowEllipse(Offset(size.width / 2f, size.height * 0.24f), Size(size.width * 0.9f, size.height * 0.5f)))
        drawEllipseGlow(colors.floor.copy(alpha = 0.6f), GlowEllipse(Offset(size.width / 2f, size.height * 1.08f), Size(size.width * 1.2f, size.height * 0.42f)), 0.72f)
        colors.confetti.takeIf { it.isNotEmpty() }?.let { palette ->
            repeat(CONFETTI_PIECES) { drawConfetti(it, palette[it % palette.size], seconds) }
        }
    }
}

/** The scene's base, its two glows, and the falling confetti's colours (empty for none). */
internal data class BackdropColors(val base: Color, val top: Color, val floor: Color, val confetti: List<Color>)

/** Piece [index]'s two fixed random numbers, the design's `sin(i·12.9898)·43758` hash. */
private fun confettiSeed(index: Int): Pair<Float, Float> =
    (abs(sin(index * 12.9898 + 2) * 43758.5453) % 1).toFloat() to (abs(sin(index * 78.233) * 12345.678) % 1).toFloat()

private fun DrawScope.drawConfetti(index: Int, color: Color, seconds: Float) {
    val (r, r2) = confettiSeed(index)
    val phase = loopPhase(seconds, 4f + r * 3.5f, offset = r2 * 7f)
    val x = size.width * (index * 37 % 100) / 100f + (r2 - 0.5f) * 120f * density * phase
    val y = -24f * density + phase * (size.height + 48f * density)
    val piece = Size(6f + r * 6f, 9f + r2 * 8f) * density
    rotate((r * 900f - 300f) * phase, pivot = Offset(x, y)) {
        drawRoundRect(color.copy(alpha = 0.85f), Offset(x - piece.width / 2f, y), piece, CornerRadius(2f * density))
    }
}

@Preview(name = "ResultBackdrop", showBackground = true, widthDp = 360, heightDp = 720)
@Composable
private fun ResultBackdropPreview() {
    ResultBackdrop(BackdropColors(ResultWinTone.background, Color(0xFFA58BFF), Color(0xFFFF5B8A), listOf(Color.White, Color.Yellow)), animate = false)
}

@Preview(name = "ResultBackdrop – Dark", showBackground = true, widthDp = 360, heightDp = 720, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultBackdropDarkPreview() {
    ResultBackdrop(BackdropColors(Color(0xFF0B1020), Color(0xFF4C5FE0), Color(0xFF27318F), emptyList()), animate = false)
}
