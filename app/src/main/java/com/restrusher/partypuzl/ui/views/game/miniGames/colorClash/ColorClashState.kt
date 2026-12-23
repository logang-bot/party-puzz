package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.runtime.Immutable
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat

enum class ColorClashPhase {
    COUNTDOWN,

    /** The countdown is clearing; nothing shows yet. */
    REVEAL,
    PLAY,

    /** Level when time ran out: the next point wins. */
    LAST_POINT,
    OVER
}

enum class ClashEffectKind { HIT, WRONG }

/** What a tap just did: the [dots] that were there, and which one was [tapped]. [roundId] tells two taps apart. */
@Immutable
data class ClashEffect(val roundId: Int, val kind: ClashEffectKind, val dots: List<ClashDot>, val tapped: Int)

/** One player's half. [sittingOut] is true for a moment after a wrong tap. */
@Immutable
data class ClashSide(
    val player: Player,
    val score: Int = 0,
    val sittingOut: Boolean = false,
    val effect: ClashEffect? = null
)

@Immutable
data class ColorClashState(
    val sides: Map<DuelSeat, ClashSide>,
    val showLoser: Boolean,
    val phase: ColorClashPhase = ColorClashPhase.COUNTDOWN,
    val countdownValue: Int = 3,
    val secondsLeft: Int = CLASH_SECONDS,
    val round: ClashRound? = null
) {
    val isLive: Boolean get() = phase == ColorClashPhase.PLAY || phase == ColorClashPhase.LAST_POINT

    /** The seconds to show, or null once the clock no longer matters. */
    val clock: Int? get() = secondsLeft.takeIf { phase <= ColorClashPhase.PLAY }

    fun side(seat: DuelSeat): ClashSide = sides.getValue(seat)

    /** The dots a player sees now: none while sitting out, or when the game isn't on. */
    fun dotsFor(seat: DuelSeat): List<ClashDot> =
        if (isLive && !side(seat).sittingOut) round?.dots?.get(seat).orEmpty() else emptyList()
}

/** How long a game lasts, before any last point. */
internal const val CLASH_SECONDS = 10

internal fun ColorClashState.withSide(seat: DuelSeat, change: (ClashSide) -> ClashSide): ColorClashState =
    copy(sides = sides + (seat to change(side(seat))))
