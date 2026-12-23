package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import androidx.compose.runtime.Immutable
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat

enum class TapWarPhase { COUNTDOWN, PLAY, OVER }

/** One player's half, and how often they have tapped it. */
@Immutable
data class TapSide(val player: Player, val taps: Int = 0)

@Immutable
data class TapWarState(
    val sides: Map<DuelSeat, TapSide>,
    val showLoser: Boolean,
    val phase: TapWarPhase = TapWarPhase.COUNTDOWN,
    val countdownValue: Int = 3,
    val secondsLeft: Int = TAP_WAR_SECONDS
) {
    /** Where the marker is: 0 in the middle, 1 all the way over for the bottom player, -1 for the top one. */
    val lead: Float
        get() = ((side(DuelSeat.BOTTOM).taps - side(DuelSeat.TOP).taps) * BAR_STEP / HALF_BAR).coerceIn(-1f, 1f)

    /** Who won, or null on a tie and until the game is over. */
    val winner: DuelSeat?
        get() = if (phase == TapWarPhase.OVER) DuelSeat.entries.firstOrNull { leadOf(it) > 0f } else null

    /** The seconds to show, or null once the game is over. */
    val clock: Int? get() = secondsLeft.takeIf { phase != TapWarPhase.OVER }

    fun side(seat: DuelSeat): TapSide = sides.getValue(seat)

    /** [lead] as [seat] sees it: above 0 when they are winning. */
    fun leadOf(seat: DuelSeat): Float = if (seat == DuelSeat.BOTTOM) lead else -lead
}

/** How long a game lasts. */
internal const val TAP_WAR_SECONDS = 10

/** How much of the bar one tap moves the marker. */
private const val BAR_STEP = 0.04f

private const val HALF_BAR = 0.5f

internal fun TapWarState.withTap(seat: DuelSeat): TapWarState =
    copy(sides = sides + (seat to side(seat).let { it.copy(taps = it.taps + 1) }))
