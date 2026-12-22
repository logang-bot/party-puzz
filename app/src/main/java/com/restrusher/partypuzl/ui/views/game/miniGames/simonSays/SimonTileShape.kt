package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

/** A tile's size in dp, which is also the space its outline and shards are drawn in. */
internal const val SIMON_TILE_WIDTH = 176f
internal const val SIMON_TILE_HEIGHT = 256f

private const val INSET = 6f
private const val CORNER_BOX = 76f
private const val BITE_RADIUS = 76f

/** How far short of a right angle the bite stops at each end: asin(12 / 76), in degrees. */
private const val BITE_TRIM = 9.08f

internal fun isRightTile(tile: Int): Boolean = tile % 2 == 1

internal fun isLowTile(tile: Int): Boolean = tile > 1

/** A rounded tile with a bite taken out for the hub, mirrored into [tile]'s corner. */
internal fun simonTilePath(tile: Int): Path = topLeftTilePath().mirroredFor(tile)

/** The part of [tile] that [shard] carries away. */
internal fun simonShardPath(tile: Int, shard: SimonShard): Path {
    val triangle = Path().apply {
        shard.corners.forEachIndexed { i, corner -> if (i == 0) moveTo(corner.x, corner.y) else lineTo(corner.x, corner.y) }
        close()
    }
    return Path().apply { op(topLeftTilePath(), triangle, PathOperation.Intersect) }.mirroredFor(tile)
}

/** Moves a point of the top-left tile to its place in [tile]. */
internal fun Offset.mirroredFor(tile: Int): Offset = Offset(
    x = if (isRightTile(tile)) SIMON_TILE_WIDTH - x else x,
    y = if (isLowTile(tile)) SIMON_TILE_HEIGHT - y else y
)

/** The tile's outline as a shape, so only taps on the tile itself count. */
internal class SimonTileShape(private val tile: Int) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val toPixels = Matrix().apply { scale(size.width / SIMON_TILE_WIDTH, size.height / SIMON_TILE_HEIGHT) }
        return Outline.Generic(simonTilePath(tile).apply { transform(toPixels) })
    }
}

private fun topLeftTilePath(): Path = Path().apply {
    val right = SIMON_TILE_WIDTH - INSET
    val bottom = SIMON_TILE_HEIGHT - INSET
    val hub = Offset(SIMON_TILE_WIDTH + INSET, SIMON_TILE_HEIGHT + INSET)
    arcTo(Rect(INSET, INSET, INSET + CORNER_BOX, INSET + CORNER_BOX), 180f, 90f, forceMoveTo = true)
    arcTo(Rect(right - CORNER_BOX, INSET, right, INSET + CORNER_BOX), 270f, 90f, forceMoveTo = false)
    arcTo(Rect(hub, BITE_RADIUS), 270f - BITE_TRIM, 2 * BITE_TRIM - 90f, forceMoveTo = false)
    arcTo(Rect(INSET, bottom - CORNER_BOX, INSET + CORNER_BOX, bottom), 90f, 90f, forceMoveTo = false)
    close()
}

private fun Path.mirroredFor(tile: Int): Path = apply {
    val matrix = Matrix()
    if (isRightTile(tile)) matrix.mirrorAcross(SIMON_TILE_WIDTH, Offset(-1f, 1f))
    if (isLowTile(tile)) matrix.mirrorAcross(SIMON_TILE_HEIGHT, Offset(1f, -1f))
    transform(matrix)
}

/** Flips the axis [direction] marks with -1, keeping the 0..[length] span in place. */
private fun Matrix.mirrorAcross(length: Float, direction: Offset) {
    translate(x = if (direction.x < 0) length else 0f, y = if (direction.y < 0) length else 0f)
    scale(direction.x, direction.y)
}
