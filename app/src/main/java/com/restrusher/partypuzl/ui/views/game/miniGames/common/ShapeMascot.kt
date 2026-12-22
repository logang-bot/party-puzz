package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.ShapeDeadTint

private const val VIEW_BOX = 128f
private const val SHAPE_SCALE = 46f
private const val HIGHLIGHT_SCALE = 43f

/** A Shape Master shape drawn as a chunky gradient token. [dead] greys it out for a loser. */
@Composable
internal fun ShapeMascot(
    shape: MiniGameShape,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
    dead: Boolean = false,
    glow: Boolean = true
) {
    val tint = if (dead) ShapeDeadTint else shape.tint
    Canvas(modifier = modifier.size(size)) {
        val unit = this.size.minDimension / VIEW_BOX
        val body = shape.outlinePath(SHAPE_SCALE * unit, center)
        if (glow && !dead) drawGlow(body, tint.secondary, unit)
        drawBody(body, tint, unit)
        drawHighlight(body, shape.outlinePath(HIGHLIGHT_SCALE * unit, center), unit)
    }
}

internal fun MiniGameShape.outlinePath(scale: Float, origin: Offset): Path = Path().apply {
    points.forEachIndexed { i, p ->
        val at = origin + p * scale
        if (i == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
    }
    close()
}

private fun DrawScope.drawGlow(body: Path, color: Color, unit: Float) {
    drawPath(body, color.copy(alpha = 0.18f), style = Stroke(width = 34f * unit, join = StrokeJoin.Round))
    drawPath(body, color.copy(alpha = 0.22f), style = Stroke(width = 22f * unit, join = StrokeJoin.Round))
}

private fun DrawScope.drawBody(body: Path, tint: MiniGameAccent, unit: Float) {
    val brush = Brush.linearGradient(
        colors = listOf(tint.primary, tint.secondary),
        start = center + Offset(-30f, -56f) * unit,
        end = center + Offset(26f, 56f) * unit
    )
    drawPath(body, brush)
    drawPath(body, brush, style = Stroke(width = 13f * unit, join = StrokeJoin.Round))
}

private fun DrawScope.drawHighlight(body: Path, inner: Path, unit: Float) {
    val measure = PathMeasure().apply { setPath(inner, false) }
    val glint = Path()
    measure.getSegment(measure.length * 0.86f, measure.length * 0.97f, glint, true)
    clipPath(body) {
        drawPath(
            glint,
            Color.White.copy(alpha = 0.5f),
            style = Stroke(width = 4.5f * unit, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Preview(name = "ShapeMascot – Light", showBackground = true)
@Composable
private fun ShapeMascotPreview() {
    ShapeMascotRow()
}

@Preview(name = "ShapeMascot – Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeMascotDarkPreview() {
    ShapeMascotRow()
}

@Composable
private fun ShapeMascotRow() {
    val shapes = remember { MiniGameShape.entries }
    Row {
        shapes.forEach { ShapeMascot(shape = it, size = 48.dp) }
        ShapeMascot(shape = MiniGameShape.STAR, size = 48.dp, dead = true)
    }
}
