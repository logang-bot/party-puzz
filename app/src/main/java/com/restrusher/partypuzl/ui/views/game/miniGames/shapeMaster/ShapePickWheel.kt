package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.MiniGameSceneRaised
import com.restrusher.partypuzl.ui.views.game.miniGames.common.MiniGameShape
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShapeMascot
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The pop when the light lands, right after the spin. */
internal const val SHAPE_POP_SECONDS = 0.45f

private const val WOBBLE_SECONDS = 2.4f
private const val ORBIT_RADIUS = 158f

private val WheelSize = 396.dp

/** The eight shapes in a ring around the [lit] one, which wobbles once the light has landed on it. */
@Composable
internal fun ShapePickWheel(lit: MiniGameShape, landed: Boolean, motion: ShapeMotion, modifier: Modifier = Modifier) {
    val clock = motion.clock
    Box(contentAlignment = Alignment.Center, modifier = modifier.requiredSize(WheelSize)) {
        Canvas(Modifier.fillMaxSize()) {
            drawWheelGlow(lit.tint, clock.progress(SHAPE_SPIN_SECONDS, SHAPE_POP_SECONDS))
        }
        ShapeMascot(
            shape = lit,
            size = 150.dp,
            modifier = Modifier
                .graphicsLayer {
                    val pop = if (landed) 1f + sin(clock.progress(SHAPE_SPIN_SECONDS, SHAPE_POP_SECONDS) * PI).toFloat() * 0.22f else 0.86f
                    scaleX = pop
                    scaleY = pop
                }
                .wobbling { if (landed && motion.animate) motion.seconds() else 0f }
        )
        MiniGameShape.entries.forEach { shape ->
            val angle = -PI / 2 + shape.ordinal * 2 * PI / MiniGameShape.entries.size
            OrbitChip(
                shape = shape,
                lit = shape == lit,
                modifier = Modifier
                    .offset((cos(angle) * ORBIT_RADIUS).dp, (sin(angle) * ORBIT_RADIUS).dp)
                    .alpha(if (landed && shape != lit) 0.42f else 1f)
            )
        }
    }
}

/** Rocks ±7° around a point low in the shape, lifting 7 dp at each end of the swing. */
private fun Modifier.wobbling(seconds: () -> Float): Modifier = graphicsLayer {
    val swing = sin(loopPhase(seconds(), WOBBLE_SECONDS) * 2 * PI).toFloat()
    transformOrigin = TransformOrigin(0.5f, 0.7f)
    rotationZ = swing * 7f
    translationY = -swing * swing * 7.dp.toPx()
}

private fun DrawScope.drawWheelGlow(tint: MiniGameAccent, landing: Float) {
    val dashes = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 6.dp.toPx()))
    drawSpot(tint.secondary, peak = 0.4f, radius = 200.dp.toPx())
    drawCircle(tint.primary.copy(alpha = 0.4f), ORBIT_RADIUS.dp.toPx(), style = Stroke(2.dp.toPx(), pathEffect = dashes))
    if (landing > 0f) drawSpot(tint.secondary, peak = 0.5f * landing, radius = 130.dp.toPx() * (0.3f + 0.7f * landing))
}

private fun DrawScope.drawSpot(color: Color, peak: Float, radius: Float) {
    val fade = arrayOf(0f to color.copy(alpha = peak), 0.5f to color.copy(alpha = peak / 3f), 0.7f to Color.Transparent)
    drawCircle(Brush.radialGradient(*fade, center = center, radius = radius), radius)
}

@Composable
private fun OrbitChip(shape: MiniGameShape, lit: Boolean, modifier: Modifier = Modifier) {
    val glow = shape.tint.secondary
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .scale(if (lit) 1.16f else 1f)
            .size(54.dp)
            .drawBehind { if (lit) drawChipGlow(glow) }
            .background(MiniGameSceneRaised, CircleShape)
            .background(if (lit) glow.copy(alpha = 0.33f) else Color.Transparent, CircleShape)
            .border(2.dp, if (lit) Color.White else glow.copy(alpha = 0.4f), CircleShape)
    ) {
        ShapeMascot(shape = shape, size = 36.dp, glow = false)
    }
}

private fun DrawScope.drawChipGlow(color: Color) {
    val radius = size.minDimension
    drawCircle(Brush.radialGradient(0.45f to color, 1f to Color.Transparent, center = center, radius = radius), radius)
}

@Preview(name = "ShapePickWheel – Spinning", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 420)
@Composable
private fun ShapePickWheelPreview() {
    ShapePickWheel(MiniGameShape.HEART, landed = false, ShapeMotion(rememberSceneClock(1f, frozen = true), { 0f }, animate = true))
}

@Preview(name = "ShapePickWheel – Dark, landed", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 420, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapePickWheelDarkPreview() {
    ShapePickWheel(MiniGameShape.STAR, landed = true, ShapeMotion(rememberSceneClock(3f, frozen = true), { 0f }, animate = true))
}
