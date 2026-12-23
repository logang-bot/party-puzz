package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.compose.ui.geometry.Offset
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

internal val previewClashRound = ClashRound(
    id = 2,
    target = ClashColor.RED,
    dots = mapOf(
        DuelSeat.BOTTOM to listOf(ClashDot(ClashColor.RED, Offset(86f, 246f)), ClashDot(ClashColor.PURPLE, Offset(190f, 134f))),
        DuelSeat.TOP to listOf(ClashDot(ClashColor.YELLOW, Offset(112f, 150f)), ClashDot(ClashColor.RED, Offset(262f, 232f)))
    )
)

private val previewTappedDots = listOf(ClashDot(ClashColor.BLUE, Offset(286f, 226f)), ClashDot(ClashColor.YELLOW, Offset(118f, 138f)))

internal val previewHit = ClashEffect(1, ClashEffectKind.HIT, previewTappedDots, tapped = 0)

internal val previewWrong = ClashEffect(1, ClashEffectKind.WRONG, previewTappedDots, tapped = 1)

internal val previewClashState = ColorClashState(
    sides = mapOf(
        DuelSeat.BOTTOM to ClashSide(introPreviewPlayers[0], score = 2),
        DuelSeat.TOP to ClashSide(introPreviewPlayers[1], score = 1)
    ),
    showLoser = false,
    phase = ColorClashPhase.PLAY,
    secondsLeft = 8,
    round = previewClashRound
)

internal val previewClashTints = DuelSeat.entries.associateWith { playerTint(it.ordinal) }
