package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import com.restrusher.partypuzl.data.models.Player

/** Who plays a duel, and whether the results show the loser. */
internal data class DuelSetup(val challenger: Player, val rival: Player, val showLoser: Boolean)
