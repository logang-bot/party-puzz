package com.restrusher.partypuzl.ui.views.game.miniGames.results

import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers

private val previewRoster = introPreviewPlayers.mapIndexed { index, player -> ResultPlayer(player, playerTint(index)) }

internal val previewDuelStandings = DuelStandings(
    challenger = DuelSide(previewRoster[0], 142),
    rival = DuelSide(previewRoster[1], 117),
    showLoser = false,
)

internal val previewWinSpec = duelResultSpec(previewDuelStandings, DuelResultStyle.TAP_WAR)

internal val previewDuelLoseSpec = duelResultSpec(previewDuelStandings.copy(showLoser = true), DuelResultStyle.TAP_WAR)

internal val previewTieSpec = duelResultSpec(
    previewDuelStandings.copy(rival = DuelSide(previewRoster[1], 142)),
    DuelResultStyle.FOLLOW_THE_SPOT,
)

internal val previewGroupLoseSpec = groupResultSpec(
    GroupStandings(roster = introPreviewPlayers, losers = listOf(introPreviewPlayers[3]), stat = 6),
    GroupResultStyle.SIMON_SAYS,
)

internal val previewSharedLoseSpec = groupResultSpec(
    GroupStandings(
        roster = introPreviewPlayers,
        losers = listOf(introPreviewPlayers[0], introPreviewPlayers[4]),
        percentScores = introPreviewPlayers.zip(listOf(38, 82, 64, 71, 38)).associate { (p, s) -> p.nickName to s },
        stat = 38,
    ),
    GroupResultStyle.CIRCLE_MASTER,
)
