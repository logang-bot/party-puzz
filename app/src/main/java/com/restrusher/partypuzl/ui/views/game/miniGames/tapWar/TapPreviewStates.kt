package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

/** The bottom player six taps ahead, with five seconds left. */
internal val previewTapState = TapWarState(
    sides = mapOf(
        DuelSeat.BOTTOM to TapSide(introPreviewPlayers[0], taps = 34),
        DuelSeat.TOP to TapSide(introPreviewPlayers[1], taps = 28)
    ),
    showLoser = false,
    phase = TapWarPhase.PLAY,
    secondsLeft = 5
)

internal val previewTapOver = previewTapState.copy(phase = TapWarPhase.OVER)

internal val previewTapTints = DuelSeat.entries.associateWith { playerTint(it.ordinal) }
