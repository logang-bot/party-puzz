package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.key
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

/** How long the winner's colour holds before the results flash in. */
internal const val TAP_ENDING_MS = 1_100L

internal enum class TapFate { WON, LOST }

/** What moves the scene: the [ending]'s script, and whether to [animate] or only fade. */
@Immutable
internal data class TapMotion(val ending: SceneClock, val animate: Boolean)

/** How the game ended for [seat]: null on a tie and until it is over. */
internal fun TapWarState.fateOf(seat: DuelSeat): TapFate? =
    winner?.let { if (it == seat) TapFate.WON else TapFate.LOST }

/** The ending's script, started when the game is [over]. */
@Composable
internal fun rememberTapEnding(over: Boolean): SceneClock =
    key(over) { rememberSceneClock(TAP_ENDING_MS / 1000f, fullSpeed = true) }
