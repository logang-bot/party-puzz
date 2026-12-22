package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import kotlin.random.Random

/**
 * How the potato looks while someone holds it. Pure atmosphere: it is never read from the fuse,
 * so it says nothing about when the boom comes. [weight] is out of 100, [heat] is 0..1.
 */
enum class PotatoLook(val weight: Int, val heat: Float) {
    CALM(40, 0.18f),
    HOT(42, 0.58f),
    CRITICAL(18, 0.92f)
}

/** A weighted random look that is never the [previous] one, so every pass visibly changes. */
internal fun pickPotatoLook(previous: PotatoLook?, random: Random = Random): PotatoLook {
    val candidates = PotatoLook.entries.filter { it != previous }
    var roll = random.nextInt(candidates.sumOf { it.weight })
    return candidates.first { look ->
        roll -= look.weight
        roll < 0
    }
}
