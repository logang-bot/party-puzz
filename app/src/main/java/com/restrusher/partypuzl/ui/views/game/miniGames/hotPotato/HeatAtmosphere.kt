package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.Ember
import com.restrusher.partypuzl.ui.theme.EmberGlow
import com.restrusher.partypuzl.ui.theme.FlameCore
import com.restrusher.partypuzl.ui.theme.FlameEdge
import com.restrusher.partypuzl.ui.theme.FlameMid
import com.restrusher.partypuzl.ui.theme.HeatAlarm
import com.restrusher.partypuzl.ui.theme.HeatAmber
import com.restrusher.partypuzl.ui.theme.HeatRed
import com.restrusher.partypuzl.ui.theme.HeatVignette
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

private const val FLAMES = 7
private const val MAX_EMBERS = 16

/** The heat around the holder: amber then red glow from the floor, a throbbing red edge, flames and embers. */
@Composable
internal fun HeatAtmosphere(heat: Float, seconds: () -> Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawAmber((heat * 1.6f).coerceIn(0f, 1f))
        drawRed(((heat - 0.35f) * 1.7f).coerceIn(0f, 1f))
        drawAlarm(((heat - 0.7f) * 3.3f).coerceIn(0f, 1f), seconds())
        repeat(FLAMES) { drawFlame(it, heat, seconds()) }
        drawEmbers(heat, seconds())
    }
}

/** Just the embers, for the scene after the explosion. */
@Composable
internal fun EmberDrift(heat: Float, seconds: () -> Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) { drawEmbers(heat, seconds()) }
}

private fun Color.faded(by: Float): Color = copy(alpha = alpha * by)

private fun DrawScope.drawAmber(strength: Float) {
    if (strength == 0f) return
    val ellipse = GlowEllipse(Offset(size.width / 2f, size.height * 1.05f), Size(size.width * 1.2f, size.height * 0.42f))
    drawEllipseGlow(HeatAmber.faded(strength), ellipse)
}

private fun DrawScope.drawRed(strength: Float) {
    if (strength == 0f) return
    val ellipse = GlowEllipse(Offset(size.width / 2f, size.height * 1.08f), Size(size.width * 1.3f, size.height * 0.55f))
    drawEllipseGlow(HeatRed.faded(strength), ellipse, fadeStop = 0.72f)
    val vignette = HeatVignette.faded(strength)
    drawRect(Brush.radialGradient(0.55f to Color.Transparent, 1f to vignette, center = Offset(size.width / 2f, size.height * 0.42f), radius = size.height * 0.9f))
}

private fun DrawScope.drawAlarm(strength: Float, seconds: Float) {
    if (strength == 0f) return
    val throb = keyframes(loopPhase(seconds, 1.1f - strength * 0.55f), 0f to 0.5f, 0.5f to 1f, 1f to 0.5f)
    val color = HeatAlarm.faded(strength * throb)
    val depth = 60.dp.toPx()
    drawRect(Brush.horizontalGradient(listOf(color, Color.Transparent), endX = depth))
    drawRect(Brush.horizontalGradient(listOf(Color.Transparent, color), startX = size.width - depth))
    drawRect(Brush.verticalGradient(listOf(color, Color.Transparent), endY = depth))
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, color), startY = size.height - depth))
}

private fun DrawScope.drawFlame(index: Int, heat: Float, seconds: Float) {
    val strength = ((heat - 0.25f) * 1.8f).coerceIn(0f, 1f)
    if (strength == 0f) return
    val period = (0.62f + index % 3 * 0.17f) * 2f
    val sway = keyframes(loopPhase(seconds, period, offset = index * 0.23f), 0f to -1f, 0.5f to 1f, 1f to -1f)
    val height = (60f + index % 3 * 26f + heat * 80f) * (1f + sway * 0.13f)
    val base = Offset(size.width * (index * 15.5f - 8f) / 100f + (37f + sway * 5f) * density, size.height + 22f * density)
    drawFlameShape(base, Size(44f - sway * 2.5f, height) * density, strength)
}

/** A soft tongue of fire standing on [base]; [reach] is its half-width and its height. */
private fun DrawScope.drawFlameShape(base: Offset, reach: Size, strength: Float) {
    val fire = Brush.radialGradient(
        0f to FlameCore, 0.28f to FlameMid, 0.58f to FlameEdge.copy(alpha = 0.8f), 1f to Color.Transparent,
        center = base, radius = reach.width
    )
    scale(scaleX = 1f, scaleY = reach.height / reach.width, pivot = base) {
        drawCircle(fire, reach.width, base, alpha = strength)
    }
}

private fun DrawScope.drawEmbers(heat: Float, seconds: Float) =
    repeat((heat.coerceIn(0f, 1f) * MAX_EMBERS).roundToInt()) { drawEmber(it, seconds) }

private fun DrawScope.drawEmber(index: Int, seconds: Float) {
    val (r, r2) = emberSeed(index)
    val phase = loopPhase(seconds, 2.4f + r * 1.8f, offset = r2 * 3.5f)
    val alpha = keyframes(phase, 0f to 0f, 0.15f to 1f, 1f to 0f)
    val x = size.width * (6 + index * 53 % 88) / 100f + (r2 - 0.5f) * 70f * density * phase
    val center = Offset(x, size.height + (8f - 430f * phase) * density)
    val radius = (1.5f + r * 2f) * density * (1f - 0.6f * phase)
    drawCircle(Brush.radialGradient(listOf(EmberGlow.copy(alpha = 0.8f), Color.Transparent), center, radius * 4f), radius * 4f, center, alpha)
    drawCircle(Ember, radius, center, alpha)
}

/** Ember [index]'s two fixed random numbers, the design's `sin(i·12.9898)·43758` hash. */
private fun emberSeed(index: Int): Pair<Float, Float> =
    (abs(sin(index * 12.9898 + 1.3) * 43758.5453) % 1).toFloat() to (abs(sin(index * 78.233) * 12345.678) % 1).toFloat()

@Preview(name = "HeatAtmosphere", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 860)
@Composable
private fun HeatAtmospherePreview() {
    HeatAtmosphere(PotatoLook.HOT.heat, { 1f })
}

@Preview(name = "HeatAtmosphere – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 860, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HeatAtmosphereDarkPreview() {
    HeatAtmosphere(PotatoLook.CRITICAL.heat, { 1f })
}
