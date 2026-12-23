package com.restrusher.partypuzl.ui.views.game.miniGames.intro

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.MiniGameArtPanel
import com.restrusher.partypuzl.ui.theme.PotatoEye
import com.restrusher.partypuzl.ui.theme.PotatoFuse
import com.restrusher.partypuzl.ui.theme.PotatoSkin
import com.restrusher.partypuzl.ui.theme.PotatoSkinHighlight
import com.restrusher.partypuzl.ui.theme.SimonBlueTint
import com.restrusher.partypuzl.ui.theme.SimonGreenTint
import com.restrusher.partypuzl.ui.theme.SimonRedTint
import com.restrusher.partypuzl.ui.theme.SimonYellowTint
import com.restrusher.partypuzl.ui.theme.TapWarArtOwnDeep
import com.restrusher.partypuzl.ui.theme.TapWarArtRivalDeep
import com.restrusher.partypuzl.ui.theme.TapWarArtRivalEdge
import com.restrusher.partypuzl.ui.views.game.miniGames.colorClash.ClashColor
import com.restrusher.partypuzl.ui.views.game.miniGames.colorClash.drawClashDot
import com.restrusher.partypuzl.ui.views.game.miniGames.colorClash.drawClashGlow

private const val ART_BOX = 150f

private val DrawScope.unit: Float get() = size.minDimension / ART_BOX
private fun DrawScope.at(x: Float, y: Float) = Offset(x * unit, y * unit)
private fun DrawScope.box(w: Float, h: Float) = Size(w * unit, h * unit)

/** A phone split between two players, both tapping, with the marker in the middle. */
internal fun DrawScope.drawTapWarArt(accent: MiniGameAccent) {
    val phone = Path().apply { addRoundRect(RoundRect(Rect(at(31f, 7f), box(88f, 136f)), CornerRadius(20f * unit))) }
    clipPath(phone) {
        drawPhoneHalf(7f, listOf(TapWarArtRivalEdge, TapWarArtRivalDeep))
        drawPhoneHalf(75f, listOf(accent.primary, TapWarArtOwnDeep))
        drawRect(MiniGameArtPanel, at(31f, 61f), box(88f, 28f))
        drawTapRipples(34f)
        drawTapRipples(116f)
    }
    drawTugMarker(accent)
}

private fun DrawScope.drawPhoneHalf(top: Float, colors: List<Color>) {
    val fill = Brush.verticalGradient(colors, startY = top * unit, endY = (top + 68f) * unit)
    drawRect(fill, at(31f, top), box(88f, 68f))
}

private fun DrawScope.drawTapRipples(y: Float) {
    drawCircle(Color.White, 8.5f * unit, at(75f, y))
    drawCircle(Color.White.copy(alpha = 0.7f), 16f * unit, at(75f, y), style = Stroke(3f * unit))
    drawCircle(Color.White.copy(alpha = 0.35f), 23f * unit, at(75f, y), style = Stroke(3f * unit))
}

private fun DrawScope.drawTugMarker(accent: MiniGameAccent) {
    drawLine(accent.primary, at(44f, 75f), at(75f, 75f), 7f * unit, StrokeCap.Round)
    drawLine(accent.secondary, at(75f, 75f), at(106f, 75f), 7f * unit, StrokeCap.Round)
    drawCircle(MiniGameArtPanel, 12f * unit, at(75f, 75f))
    drawCircle(Color.White, 8f * unit, at(75f, 75f))
}

/** Two dots, the one to tap ringed. */
internal fun DrawScope.drawColorClashArt() {
    drawClashDot(ClashColor.BLUE, at(47f, 99f), 41f * unit)
    drawClashGlow(ClashColor.RED, at(100f, 52f), 35f * unit)
    drawClashDot(ClashColor.RED, at(100f, 52f), 35f * unit)
    val dashes = PathEffect.dashPathEffect(floatArrayOf(3f * unit, 9f * unit))
    drawCircle(Color.White.copy(alpha = 0.75f), 46f * unit, at(100f, 52f), style = Stroke(3.5f * unit, cap = StrokeCap.Round, pathEffect = dashes))
}

private val simonTiles = listOf(SimonGreenTint, SimonRedTint, SimonBlueTint, SimonYellowTint)

internal fun DrawScope.drawSimonArt() {
    simonTiles.forEachIndexed { i, tint -> drawSimonTile(i, tint, lit = i == 1) }
    drawCircle(MiniGameArtPanel, 14f * unit, at(75f, 75f))
    drawCircle(Color.White, 5f * unit, at(75f, 75f))
}

private fun DrawScope.drawSimonTile(index: Int, tint: MiniGameAccent, lit: Boolean) {
    val origin = at(if (index % 2 == 1) 78f else 8f, if (index > 1) 78f else 8f)
    val radius = CornerRadius(19f * unit)
    drawRoundRect(if (lit) tint.secondary else tint.secondary.copy(alpha = 0.45f), origin, box(64f, 64f), radius)
    drawRoundRect(tint.primary.copy(alpha = if (lit) 0.6f else 0.25f), origin, box(64f, 34f), CornerRadius(17f * unit))
    if (lit) drawRoundRect(Color.White, origin, box(64f, 64f), radius, style = Stroke(4f * unit))
}

internal fun DrawScope.drawPotatoArt(accent: MiniGameAccent) {
    drawPotatoFuse(accent.secondary)
    rotate(-18f, at(72f, 84f)) {
        drawOval(PotatoSkin, at(20f, 42f), box(104f, 84f))
        drawOval(PotatoSkinHighlight.copy(alpha = 0.6f), at(32f, 54f), box(60f, 36f))
    }
    drawCircle(PotatoEye, 4f * unit, at(52f, 98f))
    drawCircle(PotatoEye, 3.5f * unit, at(94f, 70f))
    drawCircle(PotatoEye, 3f * unit, at(88f, 104f))
}

private fun DrawScope.drawPotatoFuse(spark: Color) {
    val fuse = Path().apply {
        moveTo(98f * unit, 30f * unit)
        quadraticTo(108f * unit, 16f * unit, 120f * unit, 20f * unit)
    }
    drawPath(fuse, PotatoFuse, style = Stroke(3f * unit, cap = StrokeCap.Round))
    drawCircle(spark.copy(alpha = 0.3f), 12f * unit, at(121f, 19f))
    drawCircle(spark, 7f * unit, at(121f, 19f))
}
