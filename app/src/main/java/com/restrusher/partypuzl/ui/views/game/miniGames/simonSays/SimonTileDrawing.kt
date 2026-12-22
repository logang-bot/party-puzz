package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.SimonTiles
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase

private const val NOTE_OUTLINE =
    "M-3 6 a4.5 3.6 0 1 1 -2.4 -3.2 V-10 L8 -13 V2 a4.5 3.6 0 1 1 -2.4 -3.2 V-7.5 L-2.6 -5.6 V6 Z"
private const val NOTE_SCALE = 1.7f

private val ThrowEasing = CubicBezierEasing(0.15f, 0.7f, 0.45f, 1f)
private val FallEasing = CubicBezierEasing(0.5f, 0f, 0.9f, 0.6f)

private val EdgeStroke = Stroke(width = 8f, join = StrokeJoin.Round)
private val OutlineStroke = Stroke(width = 7f, join = StrokeJoin.Round)
private val DottedStroke =
    Stroke(width = 7f, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 13f)))
private val CrackStroke = Stroke(width = 2f, join = StrokeJoin.Round)

/** A music note over a lit tile: where it starts, how far it drifts, and how long a loop takes. */
private data class FloatingNote(val from: Offset, val drift: Offset, val seconds: Float)

private val Notes = listOf(
    FloatingNote(Offset(-34f, 14f), Offset(-28f, -48f), 0.9f),
    FloatingNote(Offset(34f, 14f), Offset(26f, -56f), 1.1f),
    FloatingNote(Offset(6f, 14f), Offset(6f, -70f), 0.75f),
)

/** A shard with its outline and its centre, both in the tile's place on screen. */
internal class SimonPiece(val shard: SimonShard, val path: Path, val centre: Offset)

/** Everything a tile is drawn from, built once per tile. */
internal class SimonTileArt(val tile: Int) {
    val tones = SimonTiles[tile]
    val outline = simonTilePath(tile)
    val pieces = simonShards(tile).map { SimonPiece(it, simonShardPath(tile, it), it.centre.mirroredFor(tile)) }
    val glint = glintPath(mirrored = isRightTile(tile) && isLowTile(tile))
    val note = PathParser().parsePathString(NOTE_OUTLINE).toPath()
    val noteOrigin = Offset(if (isRightTile(tile)) 96f else 80f, if (isLowTile(tile)) 144f else 112f)
}

/** The shine along the tile's outer top corner; [mirrored] when the left one is where the hub bites. */
private fun glintPath(mirrored: Boolean): Path = Path().apply {
    fun x(value: Float) = if (mirrored) SIMON_TILE_WIDTH - value else value
    moveTo(x(22f), 66f)
    lineTo(x(22f), 52f)
    val left = minOf(x(22f), x(82f))
    arcTo(Rect(left, 22f, left + 60f, 82f), if (mirrored) 0f else 180f, if (mirrored) -90f else 90f, forceMoveTo = false)
    lineTo(x(60f), 22f)
}

/** Draws the tile in dp units: whole until it bursts, then as flying shards. */
internal fun DrawScope.drawSimonTile(art: SimonTileArt, look: SimonTileLook, seconds: () -> Float, breaking: SimonTileBreak?) {
    val burstAt = breaking?.burstAt
    scale(density, Offset.Zero) {
        if (burstAt != null && breaking.clock.seconds >= burstAt) {
            drawShards(art, look, breaking.clock.delayedSeconds(burstAt))
        } else {
            drawWholeTile(art, look)
            if (look == SimonTileLook.LIT) drawNotes(art, seconds())
            if (look == SimonTileLook.WRONG && breaking != null) drawCracks(art, breaking.clock.progress(0.08f, 0.2f))
        }
    }
}

private fun SceneClock.delayedSeconds(start: Float): Float = seconds - start

private fun DrawScope.drawShards(art: SimonTileArt, look: SimonTileLook, elapsed: Float) {
    val fill = tileBrush(art, look)
    art.pieces.forEachIndexed { index, piece ->
        val p = ((elapsed - piece.shard.lag) / piece.shard.duration).coerceIn(0f, 1f)
        if (p < 1f) drawFlyingPiece(piece, p, if (index % 4 == 0) Brush.verticalGradient(List(2) { art.tones.bright.primary }) else fill)
    }
}

/**
 * The design's `ss-shard`: for the first 38% it is thrown out, turning, then it falls 620 dp while
 * it shrinks to 70%, and fades over the last fifth.
 */
private fun DrawScope.drawFlyingPiece(piece: SimonPiece, progress: Float, fill: Brush) {
    val thrown = ThrowEasing.transform((progress / 0.38f).coerceAtMost(1f))
    val fallen = FallEasing.transform(((progress - 0.38f) / 0.62f).coerceAtLeast(0f))
    val alpha = keyframes(progress, 0.8f to 1f, 1f to 0f)
    val reach = piece.shard.throwBy * thrown
    withTransform({
        translate(reach.x * (1f + 0.5f * fallen), reach.y + 620f * fallen)
        rotate(piece.shard.spin * (0.45f * thrown + 0.55f * fallen), piece.centre)
        scale(1f - 0.3f * fallen, 1f - 0.3f * fallen, piece.centre)
    }) {
        drawPath(piece.path, fill, alpha)
        drawPath(piece.path, Color.White.copy(alpha = 0.4f * alpha), style = CrackStroke)
    }
}

private fun DrawScope.drawWholeTile(art: SimonTileArt, look: SimonTileLook) {
    val fill = tileBrush(art, look)
    if (look == SimonTileLook.LIT || look == SimonTileLook.ANSWER) drawTileGlow(art)
    drawPath(art.outline, fill)
    drawPath(art.outline, fill, style = EdgeStroke)
    drawTileEdge(art, look)
    if (look != SimonTileLook.SLEEP) {
        val shine = Color.White.copy(alpha = if (look.bright) 0.6f else 0.28f)
        drawPath(art.glint, shine, style = Stroke(6f, cap = StrokeCap.Round))
    }
}

/** Top to bottom for the upper tiles and bottom to top for the lower ones, so the light is on the outside. */
private fun tileBrush(art: SimonTileArt, look: SimonTileLook): Brush {
    val tint = tintFor(art, look)
    val colors = if (isLowTile(art.tile)) listOf(tint.secondary, tint.primary) else listOf(tint.primary, tint.secondary)
    return Brush.verticalGradient(colors, startY = 0f, endY = SIMON_TILE_HEIGHT)
}

private fun tintFor(art: SimonTileArt, look: SimonTileLook): MiniGameAccent = when {
    look.bright -> art.tones.bright
    look == SimonTileLook.AWAKE -> art.tones.mid
    else -> art.tones.dim
}

private fun DrawScope.drawTileGlow(art: SimonTileArt) = listOf(64f, 48f, 34f, 22f).forEach { width ->
    drawPath(art.outline, art.tones.bright.secondary.copy(alpha = 0.14f), style = Stroke(width, join = StrokeJoin.Round))
}

private fun DrawScope.drawTileEdge(art: SimonTileArt, look: SimonTileLook) = when (look) {
    SimonTileLook.LIT, SimonTileLook.WRONG -> drawPath(art.outline, Color.White, style = OutlineStroke)
    SimonTileLook.ANSWER -> drawPath(art.outline, Color.White, style = DottedStroke)
    SimonTileLook.SLEEP -> drawPath(art.outline, art.tones.bright.secondary.copy(alpha = 0.5f), style = CrackStroke)
    SimonTileLook.AWAKE, SimonTileLook.HAPPY -> Unit
}

private fun DrawScope.drawNotes(art: SimonTileArt, seconds: Float) = Notes.forEachIndexed { index, note ->
    val p = loopPhase(seconds, note.seconds, offset = (index + 1) * 0.31f)
    val at = art.noteOrigin + note.from + note.drift * p
    withTransform({
        translate(at.x, at.y)
        scale(NOTE_SCALE, NOTE_SCALE, Offset.Zero)
    }) {
        drawPath(art.note, Color.White, alpha = keyframes(p, 0f to 0f, 0.2f to 1f, 1f to 0f))
    }
}

private fun DrawScope.drawCracks(art: SimonTileArt, shown: Float) = art.pieces.forEachIndexed { index, piece ->
    if (index % 3 == 0) drawPath(piece.path, Color.White.copy(alpha = 0.12f * shown))
    drawPath(piece.path, Color.White.copy(alpha = 0.85f * shown), style = CrackStroke)
}
