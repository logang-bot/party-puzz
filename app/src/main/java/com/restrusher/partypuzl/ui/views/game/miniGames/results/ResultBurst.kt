package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val PIECES = 22

/** Confetti thrown out from behind the word as a win lands (the design's `hp-debris`). */
@Composable
internal fun ResultBurst(colors: List<Color>, clock: SceneClock, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(1.dp)) {
        repeat(PIECES) { drawPiece(it, colors[it % colors.size], clock) }
    }
}

private fun DrawScope.drawPiece(index: Int, color: Color, clock: SceneClock) {
    val p = easeOut(clock.progress(0.06f + (index % 4) * 0.02f, 1.1f + (index % 5) * 0.12f))
    if (p <= 0f || p >= 1f) return
    val offset = pieceOffset(index, p) * density
    translate(offset.x, offset.y) {
        rotate(keyframes(p, 0f to 0f, 0.55f to 0.6f, 1f to 1f) * pieceSpin(index), pivot = Offset.Zero) {
            drawPieceShape(index, color, keyframes(p, 0f to 0f, 0.08f to 1f, 0.55f to 1f, 1f to 0f))
        }
    }
}

/** Where piece [index] is at [progress], in dp: out to 85% of its flight by mid-way, then falling. */
private fun pieceOffset(index: Int, progress: Float): Offset {
    val flight = pieceFlight(index)
    val reach = keyframes(progress, 0f to 0f, 0.55f to 0.85f, 1f to 1f)
    return Offset(flight.x * reach, flight.y * reach + keyframes(progress, 0f to 0f, 0.55f to 0f, 1f to 150f))
}

/** Where piece [index] flies to, in dp: evenly round the circle, at one of seven speeds. */
private fun pieceFlight(index: Int): Offset {
    val angle = index.toFloat() / PIECES * 2f * PI.toFloat()
    val speed = 130f + (index * 53 % 7) * 26f
    return Offset(cos(angle) * speed, sin(angle) * speed)
}

private fun pieceSpin(index: Int): Float = (index * 97 % 720) - 360f

private fun DrawScope.drawPieceShape(index: Int, color: Color, alpha: Float) {
    val size = Size(8f + index % 3 * 3f, 12f + index % 4 * 3f) * density
    val corner = (if (index % 3 != 0) 2f else 9f) * density
    drawRoundRect(color.copy(alpha = alpha), Offset(-size.width / 2f, -size.height / 2f), size, CornerRadius(corner))
}

@Preview(name = "ResultBurst", showBackground = true, widthDp = 360, heightDp = 360)
@Composable
private fun ResultBurstPreview() {
    ResultBurst(listOf(Color.Yellow, Color.Magenta), rememberSceneClock(0.5f, frozen = true))
}

@Preview(name = "ResultBurst – Dark", showBackground = true, widthDp = 360, heightDp = 360, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultBurstDarkPreview() {
    ResultBurst(listOf(Color.White, Color.Cyan), rememberSceneClock(0.5f, frozen = true))
}
