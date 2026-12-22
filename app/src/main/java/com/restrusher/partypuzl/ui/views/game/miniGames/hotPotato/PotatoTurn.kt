package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import androidx.compose.runtime.Immutable
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

/** One player's turn as the scene draws it. */
@Immutable
internal data class PotatoTurn(
    val holder: Player,
    val next: Player?,
    val then: List<Player>,
    val tint: PlayerTint,
    val heat: Float,
    val passes: Int
)

/** The turn being played, or null before there are any players. */
internal fun HotPotatoState.turn(): PotatoTurn? = holder?.let { player ->
    PotatoTurn(player, next, then, playerTint(hold.holderIndex), hold.look.heat, hold.passes)
}

/** The turn the potato is flying towards, or null when nobody is passing. */
internal fun HotPotatoState.incomingTurn(): PotatoTurn? = incoming?.let { copy(hold = it).turn() }

internal val previewPotatoState = HotPotatoState(
    players = introPreviewPlayers,
    phase = HotPotatoPhase.HOLD,
    hold = PotatoHold(holderIndex = 0, look = PotatoLook.HOT, passes = 5),
    incoming = PotatoHold(holderIndex = 1, look = PotatoLook.CRITICAL, passes = 6),
    elapsedMs = 22_400
)

internal fun previewTurn(look: PotatoLook): PotatoTurn =
    checkNotNull(previewPotatoState.copy(hold = previewPotatoState.hold.copy(look = look)).turn())
