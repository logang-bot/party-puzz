package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import kotlin.random.Random

private const val LEFT = 66f
private const val RIGHT = 330f
private const val NEAR = 106f
private const val FAR = 268f
private const val APART = 114f
private const val CLEAR_OF_TAP = 96f
private const val TRIES = 200

/** Places for a half's two dots, clear of each other and of [lastTap], where that player's finger still is. */
internal fun pickClashSpots(lastTap: Offset?, random: Random): List<Offset> =
    generateSequence { List(2) { randomSpot(random) } }
        .take(TRIES)
        .firstOrNull { areClear(it, lastTap) }
        ?: farColumn(lastTap)

private fun randomSpot(random: Random) =
    Offset(LEFT + random.nextFloat() * (RIGHT - LEFT), NEAR + random.nextFloat() * (FAR - NEAR))

private fun areClear(spots: List<Offset>, lastTap: Offset?): Boolean =
    (spots[0] - spots[1]).getDistance() >= APART &&
        (lastTap == null || spots.all { (it - lastTap).getDistance() >= CLEAR_OF_TAP })

private fun farColumn(lastTap: Offset?): List<Offset> {
    val x = if (lastTap != null && lastTap.x < (LEFT + RIGHT) / 2f) RIGHT else LEFT
    return listOf(Offset(x, NEAR), Offset(x, FAR))
}
