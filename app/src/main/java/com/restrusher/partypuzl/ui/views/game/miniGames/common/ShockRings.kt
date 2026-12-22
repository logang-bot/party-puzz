package com.restrusher.partypuzl.ui.views.game.miniGames.common

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.pow

/** Shock rings in the order they leave: [start] is the first one's, [stagger] the gap between them, in seconds. */
@Immutable
internal data class ShockRingSet(val colors: List<Color>, val start: Float, val stagger: Float, val firstWidth: Dp)

/** Rings bursting outwards from the centre, each thinner than the last (the design's `hp-ring`). */
@Composable
internal fun ShockRings(rings: ShockRingSet, clock: SceneClock, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.requiredSize(120.dp)) {
        rings.colors.forEachIndexed { index, color ->
            val progress = clock.progress(rings.start + index * rings.stagger, 0.9f)
            drawShockRing(color, rings.firstWidth.toPx() - index * 2.dp.toPx(), progress)
        }
    }
}

/** Eases with `1 - (1 - p)^4`, close to the design's `cubic-bezier(.1,.7,.3,1)`: fast out, then coasting. */
private fun DrawScope.drawShockRing(color: Color, width: Float, progress: Float) {
    if (progress <= 0f || progress >= 1f) return
    val p = 1f - (1f - progress).pow(4)
    val growth = keyframes(p, 0f to 0.1f, 1f to 9f)
    drawCircle(
        color = color.copy(alpha = keyframes(p, 0f to 0f, 0.08f to 1f, 1f to 0f)),
        radius = (size.minDimension - width) / 2f * growth,
        style = Stroke(width * growth),
    )
}

private val previewRings = ShockRingSet(listOf(Color.White, Color.Cyan), start = 0f, stagger = 0.09f, firstWidth = 6.dp)

@Preview(name = "ShockRings", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 360, heightDp = 360)
@Composable
private fun ShockRingsPreview() {
    ShockRings(previewRings, rememberSceneClock(0.12f, frozen = true))
}

@Preview(name = "ShockRings – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 360, heightDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShockRingsDarkPreview() {
    ShockRings(previewRings, rememberSceneClock(0.2f, frozen = true))
}
