package com.restrusher.partypuzl.ui.views.game.miniGames.common

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.ShapeBoltTint
import com.restrusher.partypuzl.ui.theme.ShapeCircleTint
import com.restrusher.partypuzl.ui.theme.ShapeDiamondTint
import com.restrusher.partypuzl.ui.theme.ShapeHeartTint
import com.restrusher.partypuzl.ui.theme.ShapeHexagonTint
import com.restrusher.partypuzl.ui.theme.ShapeSquareTint
import com.restrusher.partypuzl.ui.theme.ShapeStarTint
import com.restrusher.partypuzl.ui.theme.ShapeTriangleTint
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** The eight Shape Master shapes, as closed outlines in unit space around the dot at (0, 0). */
enum class MiniGameShape(val tint: MiniGameAccent, val points: List<Offset>) {
    CIRCLE(ShapeCircleTint, regularPolygon(90, 0.95f, -PI / 2)),
    SQUARE(ShapeSquareTint, listOf(Offset(-0.82f, -0.82f), Offset(0.82f, -0.82f), Offset(0.82f, 0.82f), Offset(-0.82f, 0.82f))),
    TRIANGLE(ShapeTriangleTint, regularPolygon(3, 1.08f, -PI / 2)),
    HEART(ShapeHeartTint, heartOutline()),
    STAR(ShapeStarTint, starOutline()),
    HEXAGON(ShapeHexagonTint, regularPolygon(6, 0.98f, 0.0)),
    DIAMOND(ShapeDiamondTint, listOf(Offset(0f, -1.1f), Offset(0.82f, 0f), Offset(0f, 1.1f), Offset(-0.82f, 0f))),
    BOLT(ShapeBoltTint, listOf(Offset(0.26f, -1.12f), Offset(-0.74f, 0.2f), Offset(-0.12f, 0.2f), Offset(-0.3f, 1.12f), Offset(0.74f, -0.22f), Offset(0.12f, -0.22f))),
}

private fun regularPolygon(sides: Int, radius: Float, rotation: Double): List<Offset> =
    List(sides) { i -> polar(rotation + i * 2 * PI / sides, radius) }

private fun starOutline(): List<Offset> =
    List(10) { i -> polar(-PI / 2 + i * PI / 5, if (i % 2 == 0) 1.1f else 0.55f) }

/**
 * The classic parametric heart: x = sin³-ish(t), y = (13cos t − 5cos 2t − 2cos 3t − cos 4t) / 16.5,
 * with the exponent softened to 2.1 and the outline nudged up by 0.1 so the dot sits in its middle.
 */
private fun heartOutline(): List<Offset> = List(90) { i ->
    val t = i * 2 * PI / 90
    val x = sign(sin(t)) * abs(sin(t)).pow(2.1)
    val y = -(13 * cos(t) - 5 * cos(2 * t) - 2 * cos(3 * t) - cos(4 * t)) / 16.5 - 0.1
    Offset(x.toFloat(), y.toFloat())
}

private fun polar(angle: Double, radius: Float) =
    Offset((cos(angle) * radius).toFloat(), (sin(angle) * radius).toFloat())
