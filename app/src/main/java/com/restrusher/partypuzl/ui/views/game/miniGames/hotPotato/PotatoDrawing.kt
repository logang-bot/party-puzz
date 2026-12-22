package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.PotatoBurntBottom
import com.restrusher.partypuzl.ui.theme.PotatoBurntCrack
import com.restrusher.partypuzl.ui.theme.PotatoBurntTop
import com.restrusher.partypuzl.ui.theme.PotatoCalmBottom
import com.restrusher.partypuzl.ui.theme.PotatoCalmGlow
import com.restrusher.partypuzl.ui.theme.PotatoCalmTop
import com.restrusher.partypuzl.ui.theme.PotatoCrack
import com.restrusher.partypuzl.ui.theme.PotatoHotBottom
import com.restrusher.partypuzl.ui.theme.PotatoHotGlow
import com.restrusher.partypuzl.ui.theme.PotatoHotTop
import com.restrusher.partypuzl.ui.theme.PotatoSpots

/** The potato is drawn in the design's 128 × 108 box. */
private const val ART_WIDTH = 128f

internal val DrawScope.potatoUnit: Float get() = size.width / ART_WIDTH
internal fun DrawScope.potatoPoint(x: Float, y: Float) = Offset(x * potatoUnit, y * potatoUnit)

/** What state the potato is in: its [heat] 0..1, sizzling just before it blows, or burnt after. */
@Immutable
internal data class PotatoCondition(val heat: Float, val sizzling: Boolean = false, val burnt: Boolean = false)

private val potatoSpots = listOf(
    Offset(34f, 78f) to Size(9f, 6f),
    Offset(99f, 74f) to Size(10f, 6.8f),
    Offset(92f, 26f) to Size(8f, 5.2f),
    Offset(28f, 42f) to Size(6.8f, 4.8f),
)

/** The potato, with a lit fuse unless it is burnt. The fuse and the glow are drawn outside its bounds. */
@Composable
internal fun HotPotatoArt(
    condition: PotatoCondition,
    seconds: () -> Float,
    modifier: Modifier = Modifier,
    width: Dp = PotatoWidth
) {
    Canvas(modifier = modifier.size(width, width * (PotatoHeight / PotatoWidth))) {
        if (!condition.burnt) drawPotatoGlow(condition.heat)
        drawPotatoBody(condition)
        if (!condition.burnt) drawPotatoFuse(condition, seconds())
        drawCracks(condition)
    }
}

private fun DrawScope.drawPotatoGlow(heat: Float) {
    val color = lerp(PotatoCalmGlow, PotatoHotGlow, heat).copy(alpha = 0.25f + heat * 0.65f)
    val radius = (62f + 12f + heat * 40f) * potatoUnit
    scale(scaleX = 1f, scaleY = 0.86f, pivot = center) {
        drawCircle(Brush.radialGradient(0.55f to color, 1f to Color.Transparent, center = center, radius = radius), radius)
    }
}

private fun DrawScope.drawPotatoBody(condition: PotatoCondition) {
    drawPath(potatoOutline(), Brush.linearGradient(skinColors(condition), Offset.Zero, Offset(size.width * 0.6f, size.height)))
    potatoSpots.forEach { (center, spot) ->
        drawOval(PotatoSpots, potatoPoint(center.x - spot.width / 2f, center.y - spot.height / 2f), spot * potatoUnit)
    }
    if (!condition.burnt) drawShine()
}

private fun DrawScope.potatoOutline(): Path = Path().apply {
    val u = potatoUnit
    moveTo(16f * u, 58f * u)
    cubicTo(8f * u, 34f * u, 36f * u, 12f * u, 66f * u, 12f * u)
    cubicTo(96f * u, 12f * u, 120f * u, 30f * u, 118f * u, 58f * u)
    cubicTo(116f * u, 86f * u, 92f * u, 100f * u, 62f * u, 98f * u)
    cubicTo(34f * u, 96f * u, 22f * u, 82f * u, 16f * u, 58f * u)
    close()
}

private fun skinColors(condition: PotatoCondition): List<Color> {
    if (condition.burnt) return listOf(PotatoBurntTop, PotatoBurntBottom)
    val mix = (condition.heat * 1.15f).coerceIn(0f, 1f)
    return listOf(lerp(PotatoCalmTop, PotatoHotTop, mix), lerp(PotatoCalmBottom, PotatoHotBottom, mix))
}

private fun DrawScope.drawShine() {
    val u = potatoUnit
    val shine = Path().apply {
        moveTo(30f * u, 36f * u)
        cubicTo(38f * u, 24f * u, 56f * u, 18f * u, 72f * u, 18f * u)
    }
    drawPath(shine, Color.White.copy(alpha = 0.4f), style = Stroke(5f * u, cap = StrokeCap.Round))
}

private fun DrawScope.drawCracks(condition: PotatoCondition) {
    val alpha = if (condition.burnt) 0.9f else ((condition.heat - 0.6f) * 2.6f).coerceIn(0f, 1f)
    if (alpha == 0f) return
    val color = if (condition.burnt) PotatoBurntCrack else PotatoCrack
    val stroke = Stroke(2.6f * potatoUnit, cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(crackPath(), color, alpha, stroke)
}

private fun DrawScope.crackPath(): Path = Path().apply {
    addCrack(listOf(potatoPoint(64f, 14f), potatoPoint(58f, 32f), potatoPoint(69f, 43f), potatoPoint(60f, 58f)))
    addCrack(listOf(potatoPoint(106f, 36f), potatoPoint(91f, 48f), potatoPoint(98f, 61f)))
    addCrack(listOf(potatoPoint(28f, 72f), potatoPoint(43f, 67f), potatoPoint(47f, 82f)))
}

private fun Path.addCrack(points: List<Offset>) {
    moveTo(points[0].x, points[0].y)
    points.drop(1).forEach { lineTo(it.x, it.y) }
}

@Preview(name = "HotPotatoArt", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun HotPotatoArtPreview() {
    Row {
        PotatoLook.entries.forEach { HotPotatoArt(PotatoCondition(it.heat), { 0.2f }, Modifier.padding(40.dp)) }
    }
}

@Preview(name = "HotPotatoArt – Dark", showBackground = true, backgroundColor = 0xFF120C0B, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoArtDarkPreview() {
    Row {
        HotPotatoArt(PotatoCondition(1f, burnt = true), { 0f }, Modifier.padding(40.dp))
        HotPotatoArt(PotatoCondition(0.92f, sizzling = true), { 0.2f }, Modifier.padding(40.dp))
    }
}
