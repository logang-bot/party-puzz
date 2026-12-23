package com.restrusher.partypuzl.ui.views.game.miniGames.common

import kotlin.random.Random
import kotlin.time.TimeSource

/** Where a game gets its luck and its time, so tests can fix both. */
internal class MiniGameChance(
    val random: Random = Random,
    val timeSource: TimeSource = TimeSource.Monotonic
)
