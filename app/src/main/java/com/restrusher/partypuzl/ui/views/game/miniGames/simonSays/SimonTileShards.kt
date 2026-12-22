package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import androidx.compose.ui.geometry.Offset
import kotlin.math.floor
import kotlin.math.sin

private const val COLUMNS = 3
private const val ROWS = 4
private const val HUB_GAP = 6f

/**
 * One piece of a broken tile. [corners] are in the top-left tile's space, like the tile outline.
 * [throwBy] is where it flies on screen, in dp, and [spin] how far it turns, in degrees. It
 * leaves [lag] seconds after the tile bursts and is gone [duration] seconds later.
 */
internal data class SimonShard(
    val corners: List<Offset>,
    val throwBy: Offset,
    val spin: Float,
    val lag: Float,
    val duration: Float
) {
    val centre: Offset get() = corners.reduce(Offset::plus) / corners.size.toFloat()
}

/** A jittered grid cut into triangles, thrown away from the hub. A tile always breaks the same way. */
internal fun simonShards(tile: Int): List<SimonShard> {
    val noise = ShardNoise(tile)
    val points = gridPoints(noise)
    val cells = List(ROWS * COLUMNS) { it % COLUMNS to it / COLUMNS }
    return cells
        .flatMap { (x, y) -> cutCell(cellCorners(points, x, y), alongMain = noise.at(x * 7 + y) > 0.5f) }
        .mapIndexed { index, corners -> thrownShard(corners, index, noise) }
}

/** The grid's corners, each one inside the tile nudged by up to 17 across and 19 down. */
private fun gridPoints(noise: ShardNoise): List<Offset> = List((ROWS + 1) * (COLUMNS + 1)) { n ->
    val column = n % (COLUMNS + 1)
    val row = n / (COLUMNS + 1)
    val nudgeX = if (column % COLUMNS == 0) 0f else noise.centred(n) * 34f
    val nudgeY = if (row % ROWS == 0) 0f else noise.centred(n + 40) * 38f
    Offset(column * SIMON_TILE_WIDTH / COLUMNS + nudgeX, row * SIMON_TILE_HEIGHT / ROWS + nudgeY)
}

private fun cellCorners(points: List<Offset>, x: Int, y: Int): List<Offset> {
    val topLeft = y * (COLUMNS + 1) + x
    val bottomLeft = topLeft + COLUMNS + 1
    return listOf(points[topLeft], points[topLeft + 1], points[bottomLeft + 1], points[bottomLeft])
}

private fun cutCell(cell: List<Offset>, alongMain: Boolean): List<List<Offset>> {
    val (a, b, c, d) = cell
    return if (alongMain) listOf(listOf(a, b, c), listOf(a, c, d)) else listOf(listOf(a, b, d), listOf(b, c, d))
}

private fun thrownShard(corners: List<Offset>, index: Int, noise: ShardNoise): SimonShard {
    val n = 80 + index
    val shard = SimonShard(corners, Offset.Zero, noise.centred(n + 30) * 620f, noise.at(n + 60) * 0.06f, 0.95f + noise.at(n + 90) * 0.35f)
    val fromHub = Offset(SIMON_TILE_WIDTH + HUB_GAP, SIMON_TILE_HEIGHT + HUB_GAP) - shard.centre
    val reach = fromHub / fromHub.getDistance() * (46f + noise.at(n) * 90f)
    return shard.copy(throwBy = Offset(reach.x * noise.outwardX, reach.y * noise.outwardY - 40f))
}

/** Repeatable noise for one tile: the fractional part of 43758.5453 · sin(91.337·(n + 1) + 17.13·tile). */
private class ShardNoise(private val tile: Int) {
    val outwardX = if (isRightTile(tile)) 1f else -1f
    val outwardY = if (isLowTile(tile)) 1f else -1f

    fun at(n: Int): Float {
        val value = sin((n + 1) * 91.337 + tile * 17.13) * 43758.5453
        return (value - floor(value)).toFloat()
    }

    fun centred(n: Int): Float = at(n) - 0.5f
}
