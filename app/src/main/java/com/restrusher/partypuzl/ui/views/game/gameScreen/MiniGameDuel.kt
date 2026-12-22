package com.restrusher.partypuzl.ui.views.game.gameScreen

import com.restrusher.partypuzl.data.models.Player

/**
 * A two-player mini-game about to start. [showLoser] asks its results screen for the loser
 * rather than the winner, because a game mode will punish them next.
 */
data class MiniGameDuel(
    val miniGame: MiniGame,
    val challenger: Player,
    val rival: Player,
    val showLoser: Boolean
)
