package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** The dot's colour flashing across the half, under the new dots. */
@Composable
internal fun ClashHitGlow(dot: ClashDot, clock: SceneClock, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize().graphicsLayer { alpha = blink(clock.progress(0f, 0.5f)) }) {
        val radius = 210.dp.toPx()
        val glow = listOf(dot.color.tint.secondary.copy(alpha = 0.53f), Color.Transparent)
        drawCircle(Brush.radialGradient(glow, dot.centre * density, radius), radius, dot.centre * density)
    }
}

/** A rightly tapped dot: it bursts, and a "+1" rises from it. Without [animate] only the "+1" fades. */
@Composable
internal fun ClashHitEffect(dot: ClashDot, clock: SceneClock, animate: Boolean, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.centredAt(dot.centre).size((CLASH_DOT_RADIUS * 2f).dp)) {
            if (animate) Canvas(Modifier.fillMaxSize()) { drawBurst(dot.color, clock) }
            Text(
                text = stringResource(R.string.color_clash_point),
                style = TextStyle(fontFamily = bodyFontFamily, fontSize = 46.sp, color = Color.White, shadow = PointShadow),
                maxLines = 1,
                softWrap = false,
                modifier = if (animate) Modifier.risingAway(clock) else Modifier.graphicsLayer { alpha = blink(clock.progress(0f, 0.7f)) }
            )
        }
    }
}

private val PointShadow = Shadow(Color.Black.copy(alpha = 0.6f), Offset(0f, 4f), blurRadius = 20f)

/** In quickly, held, then out (`cc-blink`). */
internal fun blink(progress: Float): Float = keyframes(easeOut(progress), 0f to 0f, 0.18f to 1f, 0.6f to 1f, 1f to 0f)

private fun Modifier.risingAway(clock: SceneClock): Modifier = graphicsLayer {
    val p = easeOut(clock.progress(0f, 0.7f))
    val scale = keyframes(p, 0f to 0.6f, 0.25f to 1.1f, 1f to 1f)
    scaleX = scale
    scaleY = scale
    translationY = keyframes(p, 0f to 8f, 0.25f to -6f, 1f to -46f) * density
    alpha = keyframes(p, 0f to 0f, 0.25f to 1f, 0.7f to 1f, 1f to 0f)
}

private fun DrawScope.drawBurst(color: ClashColor, clock: SceneClock) {
    drawBurstRing(easeOut(clock.progress(0f, 0.45f)))
    val p = easeOut(clock.progress(0f, 0.55f))
    if (p >= 1f) return
    clashShards.forEachIndexed { index, shard ->
        drawShard(shard, if (index % 4 == 0) Color.White else color.tint.secondary, p)
    }
}

private fun DrawScope.drawBurstRing(progress: Float) {
    val growth = keyframes(progress, 0f to 0.8f, 1f to 2.7f)
    val stroke = Stroke(4f * growth * density)
    drawCircle(Color.White.copy(alpha = 1f - progress), CLASH_DOT_RADIUS * growth * density, style = stroke)
}

private fun DrawScope.drawShard(shard: ClashShard, color: Color, progress: Float) {
    val shrink = (1f - 0.6f * progress) * density
    val at = center + shard.throwBy * (progress * density)
    withTransform({
        translate(at.x, at.y)
        rotate(shard.spin * progress, Offset.Zero)
        scale(shrink, shrink, Offset.Zero)
    }) { drawPath(shard.outline, color, alpha = keyframes(progress, 0.55f to 1f, 1f to 0f)) }
}

@Preview(name = "ClashHitEffect", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun ClashHitEffectPreview() {
    val dot = previewHit.dots.first()
    val clock = rememberSceneClock(0.1f, frozen = true)
    ClashHitGlow(dot, clock)
    ClashHitEffect(dot, clock, animate = true)
}

@Preview(name = "ClashHitEffect – Dark, reduce motion", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashHitEffectDarkPreview() {
    ClashHitEffect(previewHit.dots.last(), rememberSceneClock(0.1f, frozen = true), animate = false)
}
