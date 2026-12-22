package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.DebrisChunk
import com.restrusher.partypuzl.ui.theme.DebrisChunkDark
import com.restrusher.partypuzl.ui.theme.DebrisChunkLight
import com.restrusher.partypuzl.ui.theme.DebrisCrumb
import com.restrusher.partypuzl.ui.theme.Ember
import com.restrusher.partypuzl.ui.theme.EmberGlow
import com.restrusher.partypuzl.ui.theme.FlameEdge
import com.restrusher.partypuzl.ui.theme.FlameMid
import com.restrusher.partypuzl.ui.theme.SmokeCore
import com.restrusher.partypuzl.ui.theme.SmokeEdge
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRingSet
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRings
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val DEBRIS_PIECES = 20

private enum class DebrisKind { EMBER, CRUMB, CHUNK }

/** One puff of smoke: where it starts, how far it drifts sideways (dp), and when. */
private data class SmokePuff(val origin: Offset, val drift: Float, val beat: SceneBeat)

private val smokePuffs = listOf(
    SmokePuff(Offset(-30f, 14f), -60f, SceneBeat(0.38f, 2.4f)),
    SmokePuff(Offset(36f, 6f), 40f, SceneBeat(0.46f, 2.6f)),
    SmokePuff(Offset(0f, 30f), -10f, SceneBeat(0.54f, 2.8f)),
    SmokePuff(Offset(52f, -10f), 80f, SceneBeat(0.62f, 2.6f)),
    SmokePuff(Offset(-52f, -4f), -90f, SceneBeat(0.7f, 2.6f)),
)

private val blastRings = ShockRingSet(listOf(Color.White, FlameMid, FlameEdge), start = SIZZLE_SECONDS, stagger = 0.08f, firstWidth = 7.dp)

/** Smoke, shock rings and bits of potato, all thrown out from the centre of this composable. */
@Composable
internal fun ExplosionParticles(clock: SceneClock, modifier: Modifier = Modifier) {
    Box(contentAlignment = Alignment.Center, modifier = modifier) {
        Canvas(modifier = Modifier.size(1.dp)) { smokePuffs.forEach { drawSmoke(it, clock) } }
        ShockRings(blastRings, clock)
        Canvas(modifier = Modifier.size(1.dp)) { repeat(DEBRIS_PIECES) { drawDebris(it, clock) } }
    }
}

private fun DrawScope.drawSmoke(puff: SmokePuff, clock: SceneClock) {
    val p = easeOut(clock.progress(puff.beat.start, puff.beat.duration))
    if (p <= 0f || p >= 1f) return
    val center = Offset(puff.origin.x + puff.drift * p, puff.origin.y - 170f * p) * density
    val radius = 55f * density * keyframes(p, 0f to 0.3f, 1f to 2.7f)
    val smoke = Brush.radialGradient(0f to SmokeCore, 0.5f to SmokeEdge, 0.8f to Color.Transparent, center = center, radius = radius)
    drawCircle(smoke, radius, center, alpha = keyframes(p, 0f to 0f, 0.2f to 0.6f, 1f to 0f))
}

private fun DrawScope.drawDebris(index: Int, clock: SceneClock) {
    val p = easeOut(clock.progress(0.31f + index % 5 * 0.015f, 1.2f + index % 6 * 0.12f))
    if (p <= 0f || p >= 1f) return
    val at = debrisOffset(index, p) * density
    val spin = (index * 97 % 360 - 180) * keyframes(p, 0f to 0f, 0.55f to 0.6f, 1f to 1f)
    translate(at.x, at.y) {
        rotate(spin, pivot = Offset.Zero) {
            drawDebrisPiece(index, keyframes(p, 0f to 0f, 0.08f to 1f, 0.55f to 1f, 1f to 0f))
        }
    }
}

/** Where piece [index] is at [progress], in dp: 85% of its flight by mid-way, then falling. */
private fun debrisOffset(index: Int, progress: Float): Offset {
    val angle = index.toFloat() / DEBRIS_PIECES * 2f * PI.toFloat() + index % 3 * 0.21f
    val speed = 110f + index * 53 % 7 * 34f
    val reach = keyframes(progress, 0f to 0f, 0.55f to 0.85f, 1f to 1f)
    val fall = keyframes(progress, 0.55f to 0f, 1f to 120f + index % 5 * 30f)
    return Offset(cos(angle) * speed * 1.25f * reach, (sin(angle) * speed - 40f) * reach + fall)
}

private fun DrawScope.drawDebrisPiece(index: Int, alpha: Float) {
    val kind = debrisKind(index)
    val width = debrisWidth(kind, index) * density
    val topLeft = Offset(-width / 2f, -width * 0.41f)
    val piece = Size(width, width * 0.82f)
    when (kind) {
        DebrisKind.EMBER -> drawHotBit(width, alpha)
        DebrisKind.CRUMB -> drawOval(DebrisCrumb, topLeft, piece, alpha)
        DebrisKind.CHUNK -> drawOval(chunkBrush(topLeft, width), topLeft, piece, alpha)
    }
}

private fun debrisKind(index: Int): DebrisKind = when (index % 4) {
    0 -> DebrisKind.EMBER
    1 -> DebrisKind.CRUMB
    else -> DebrisKind.CHUNK
}

private fun debrisWidth(kind: DebrisKind, index: Int): Float = when (kind) {
    DebrisKind.EMBER -> 5f + index % 3 * 2f
    DebrisKind.CRUMB -> 8f + index % 3 * 3f
    DebrisKind.CHUNK -> 16f + index % 4 * 5f
}

private fun DrawScope.drawHotBit(width: Float, alpha: Float) {
    val glow = Brush.radialGradient(listOf(EmberGlow, Color.Transparent), Offset.Zero, width * 2f)
    drawCircle(glow, width * 2f, Offset.Zero, alpha)
    drawCircle(Ember, width / 2f, Offset.Zero, alpha)
}

private fun chunkBrush(topLeft: Offset, width: Float): Brush = Brush.radialGradient(
    0f to DebrisChunkLight, 0.6f to DebrisChunk, 1f to DebrisChunkDark,
    center = topLeft + Offset(width * 0.35f, width * 0.25f), radius = width * 0.8f
)

@Preview(name = "ExplosionParticles", showBackground = true, backgroundColor = 0xFF120C0B, widthDp = 396, heightDp = 500)
@Composable
private fun ExplosionParticlesPreview() {
    ExplosionParticles(rememberSceneClock(0.5f, frozen = true))
}

@Preview(name = "ExplosionParticles – Dark", showBackground = true, backgroundColor = 0xFF120C0B, widthDp = 396, heightDp = 500, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExplosionParticlesDarkPreview() {
    ExplosionParticles(rememberSceneClock(0.9f, frozen = true))
}
