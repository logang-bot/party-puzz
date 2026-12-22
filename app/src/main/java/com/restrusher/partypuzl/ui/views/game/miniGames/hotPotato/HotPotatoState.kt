package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import com.restrusher.partypuzl.data.models.Player

private const val MAX_THEN = 3

/** [REVEAL][HotPotatoPhase.REVEAL] is the moment the countdown clears; the fuse is lit only after it. */
enum class HotPotatoPhase { COUNTDOWN, REVEAL, HOLD, PASS, BOOM }

/** One player's turn with the potato. [holderIndex] is their place in the roster. */
data class PotatoHold(
    val holderIndex: Int = 0,
    val look: PotatoLook = PotatoLook.CALM,
    val passes: Int = 0
)

data class HotPotatoState(
    val players: List<Player> = emptyList(),
    val phase: HotPotatoPhase = HotPotatoPhase.COUNTDOWN,
    val countdownValue: Int = 3,
    val hold: PotatoHold = PotatoHold(),
    /** The turn the potato is flying towards; set only during [HotPotatoPhase.PASS]. */
    val incoming: PotatoHold? = null,
    /** How long the game lasted; set at the boom. */
    val elapsedMs: Long = 0
) {
    val holder: Player? get() = players.getOrNull(hold.holderIndex)
    val next: Player? get() = safe.firstOrNull()

    /** Who comes after [next], for the "Then" stack. */
    val then: List<Player> get() = safe.drop(1).take(MAX_THEN)

    /** Everyone but the holder, in the order the potato would reach them. */
    val safe: List<Player> get() = players.drop(hold.holderIndex + 1) + players.take(hold.holderIndex)
}
