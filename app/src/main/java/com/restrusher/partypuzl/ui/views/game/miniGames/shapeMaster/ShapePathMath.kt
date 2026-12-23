package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp

/** [count] points evenly spaced along [line], which needs at least two of its own. */
internal fun resample(line: List<Offset>, count: Int, closed: Boolean): List<Offset> {
    val path = if (closed) line + line.first() else line
    val travelled = path.zipWithNext { a, b -> (b - a).getDistance() }.runningFold(0f, Float::plus)
    val step = travelled.last() / if (closed) count else count - 1
    return List(count) { pointAt(path, travelled, it * step) }
}

/** How far [point] is from the nearest part of [line]. */
internal fun distanceToLine(point: Offset, line: List<Offset>, closed: Boolean): Float {
    val open = (1 until line.size).minOf { distanceToSegment(point, line[it - 1], line[it]) }
    return if (closed) minOf(open, distanceToSegment(point, line.last(), line.first())) else open
}

internal fun lineLength(line: List<Offset>): Float =
    line.zipWithNext { a, b -> (b - a).getDistance() }.sum()

/**
 * Whether [point] is inside [line] once its two ends are joined: a ray going right from the point
 * crosses the outline an odd number of times.
 */
internal fun encloses(line: List<Offset>, point: Offset): Boolean =
    line.indices.count { rayCrosses(point, line[it], line[(it + 1) % line.size]) } % 2 == 1

private fun pointAt(path: List<Offset>, travelled: List<Float>, distance: Float): Offset {
    val next = travelled.binarySearch(distance).let { if (it < 0) -it - 1 else it }.coerceIn(1, path.lastIndex)
    val length = travelled[next] - travelled[next - 1]
    val along = if (length > 0f) (distance - travelled[next - 1]) / length else 0f
    return lerp(path[next - 1], path[next], along.coerceIn(0f, 1f))
}

/** Projects [point] onto the segment, held between its two ends. */
private fun distanceToSegment(point: Offset, from: Offset, to: Offset): Float {
    val span = to - from
    val lengthSquared = span.getDistanceSquared()
    val reach = point - from
    val along = if (lengthSquared > 0f) (reach.x * span.x + reach.y * span.y) / lengthSquared else 0f
    return (reach - span * along.coerceIn(0f, 1f)).getDistance()
}

private fun rayCrosses(point: Offset, from: Offset, to: Offset): Boolean {
    if ((from.y > point.y) == (to.y > point.y)) return false
    return point.x < from.x + (to.x - from.x) * (point.y - from.y) / (to.y - from.y)
}
