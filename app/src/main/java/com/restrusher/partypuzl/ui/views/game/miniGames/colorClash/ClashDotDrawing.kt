package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/** A flat, shiny dot. Sizes are in pixels, so the board, the middle circle and the intro art share it. */
internal fun DrawScope.drawClashDot(color: ClashColor, center: Offset, radius: Float) {
    val topLeft = center - Offset(radius, radius)
    val fill = Brush.linearGradient(
        0f to color.tint.primary, 0.62f to color.tint.secondary,
        start = topLeft, end = topLeft + Offset(radius, radius * 2f)
    )
    drawCircle(fill, radius, center)
    drawShine(center, radius)
}

/** The highlight along the top left: an arc from 194° to 255° at 72% of the radius. */
private fun DrawScope.drawShine(center: Offset, radius: Float) {
    val reach = radius * 0.72f
    drawArc(
        color = Color.White.copy(alpha = 0.7f),
        startAngle = 194f,
        sweepAngle = 61f,
        useCenter = false,
        topLeft = center - Offset(reach, reach),
        size = Size(reach * 2f, reach * 2f),
        style = Stroke(radius * 0.12f, cap = StrokeCap.Round)
    )
}

/** The dot's own light on the dark around it, reaching [reach] times as far as the dot. */
internal fun DrawScope.drawClashGlow(color: ClashColor, center: Offset, radius: Float, reach: Float = 1.5f) {
    val glow = Brush.radialGradient(
        0.6f to color.tint.secondary.copy(alpha = 0.6f), 1f to Color.Transparent,
        center = center, radius = radius * reach
    )
    drawCircle(glow, radius * reach, center)
}
