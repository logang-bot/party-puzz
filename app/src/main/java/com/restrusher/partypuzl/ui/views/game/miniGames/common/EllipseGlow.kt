package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale

/** Where a CSS radial gradient sits: its [center], and [radii] as half-width and half-height. */
internal data class GlowEllipse(val center: Offset, val radii: Size)

/**
 * A CSS `radial-gradient(<rx> <ry> at <center>, color 0%, transparent <fadeStop>)` over the
 * whole draw area.
 */
internal fun DrawScope.drawEllipseGlow(color: Color, ellipse: GlowEllipse, fadeStop: Float = 0.7f) =
    drawEllipseGlow(arrayOf(0f to color, fadeStop to Color.Transparent), ellipse)

/** The same, with any number of `position to color` [stops]. */
internal fun DrawScope.drawEllipseGlow(stops: Array<Pair<Float, Color>>, ellipse: GlowEllipse) {
    val (center, radii) = ellipse
    scale(scaleX = 1f, scaleY = radii.height / radii.width, pivot = center) {
        drawRect(
            brush = Brush.radialGradient(*stops, center = center, radius = radii.width),
            topLeft = Offset(0f, center.y - (center.y) * radii.width / radii.height),
            size = Size(size.width, size.height * radii.width / radii.height),
        )
    }
}
