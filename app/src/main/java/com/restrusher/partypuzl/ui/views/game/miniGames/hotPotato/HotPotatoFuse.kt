package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import kotlin.math.ln
import kotlin.random.Random

private const val MIN_BURN_MS = 5_000L
private const val MEAN_EXTRA_MS = 5_000.0
private const val MIN_PASSES = 2
private const val SAFE_AFTER_LANDING_MS = 1_000L

/** The hidden fuse, set once per game. Times are milliseconds since the game started. */
internal data class HotPotatoFuse(val burnMs: Long) {

    /**
     * When the potato blows if it stays with the player it reached at [landedAtMs], or null while
     * it has had too few [passes] to blow at all. A boom due right after a landing waits.
     */
    fun boomAtMs(passes: Int, landedAtMs: Long): Long? =
        if (passes < MIN_PASSES) null else maxOf(burnMs, landedAtMs + SAFE_AFTER_LANDING_MS)
}

/**
 * Draws a fuse: a fixed minimum plus an exponential extra, `-mean · ln(1 - u)`. The exponential
 * is memoryless, so once past the minimum every second is equally likely to be the last.
 */
internal fun drawFuse(random: Random = Random): HotPotatoFuse =
    HotPotatoFuse(MIN_BURN_MS + (-MEAN_EXTRA_MS * ln(1.0 - random.nextDouble())).toLong())
