package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private const val CORE_PIECES = 5
private const val RIM_PIECES = 11
private const val CORE_RADIUS = CLASH_DOT_RADIUS / 2f

/** One piece of a burst dot, in dp from its centre: where it flies, and how far it turns, in degrees. */
internal class ClashShard(val outline: Path, val throwBy: Offset, val spin: Float)

/** A slice of a ring: from [start] degrees over [sweep], between the [inner] and [outer] radius. */
private data class RingSlice(val start: Float, val sweep: Float, val inner: Float, val outer: Float)

/** Five wedges from the middle of a dot and eleven from its rim. Cut once, so every dot breaks the same way. */
internal val clashShards: List<ClashShard> by lazy {
    val core = List(CORE_PIECES) { RingSlice(it * 360f / CORE_PIECES, 360f / CORE_PIECES, 0f, CORE_RADIUS) }
    val rim = List(RIM_PIECES) { RingSlice(it * 360f / RIM_PIECES, 360f / RIM_PIECES, CORE_RADIUS, CLASH_DOT_RADIUS) }
    (core + rim).mapIndexed(::thrownShard)
}

private fun thrownShard(index: Int, slice: RingSlice): ClashShard {
    val luck = shardNoise(index)
    val reach = (if (index < CORE_PIECES) 34f else 62f) + luck * 52f
    return ClashShard(outlineOf(slice), polar(reach, slice.start + slice.sweep / 2f), (luck - 0.5f) * 500f)
}

/** Repeatable noise: the fractional part of 43758.5453 · sin(91.337·(n + 1)). */
private fun shardNoise(n: Int): Float {
    val value = sin((n + 1) * 91.337) * 43758.5453
    return (value - floor(value)).toFloat()
}

private fun outlineOf(slice: RingSlice): Path = Path().apply {
    val from = polar(slice.inner, slice.start)
    val to = polar(slice.inner, slice.start + slice.sweep)
    moveTo(from.x, from.y)
    arcTo(Rect(Offset.Zero, slice.outer), slice.start, slice.sweep, forceMoveTo = false)
    lineTo(to.x, to.y)
    close()
}

private fun polar(radius: Float, degrees: Float): Offset {
    val angle = degrees * PI.toFloat() / 180f
    return Offset(cos(angle) * radius, sin(angle) * radius)
}
