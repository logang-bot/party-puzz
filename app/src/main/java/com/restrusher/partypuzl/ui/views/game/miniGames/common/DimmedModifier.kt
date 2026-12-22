package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas

/** How washed-out a dimmed player looks: the CSS `saturate()` and `brightness()` pair. */
internal data class Dimming(val saturation: Float, val brightness: Float)

/** The loser's look on the results screen. */
internal val LoserDimming = Dimming(saturation = 0.55f, brightness = 0.82f)

/** The beaten side of a score row. */
internal val ScoreRowDimming = Dimming(saturation = 0.25f, brightness = 0.8f)

/** Draws the content through a desaturate-and-darken filter. Works on every API level. */
internal fun Modifier.dimmed(dimming: Dimming): Modifier {
    val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(dimmingMatrix(dimming)) }
    return drawWithContent {
        drawIntoCanvas { canvas ->
            canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
            drawContent()
            canvas.restore()
        }
    }
}

private fun dimmingMatrix(dimming: Dimming): ColorMatrix {
    val b = dimming.brightness
    val matrix = ColorMatrix().apply { setToSaturation(dimming.saturation) }
    matrix.timesAssign(ColorMatrix(floatArrayOf(b, 0f, 0f, 0f, 0f, 0f, b, 0f, 0f, 0f, 0f, 0f, b, 0f, 0f, 0f, 0f, 0f, 1f, 0f)))
    return matrix
}
