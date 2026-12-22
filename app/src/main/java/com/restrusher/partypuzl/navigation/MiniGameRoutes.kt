package com.restrusher.partypuzl.navigation

import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGame
import com.restrusher.partypuzl.ui.views.game.gameScreen.MiniGameDuel

/** The route that plays [duel], or null for a game that isn't a duel. */
internal fun duelRouteFor(duel: MiniGameDuel): Any? = when (duel.miniGame) {
    MiniGame.FOLLOW_THE_SPOT -> followTheSpotRoute(duel)
    MiniGame.TAP_WAR -> tapWarRoute(duel)
    else -> null
}

private fun followTheSpotRoute(duel: MiniGameDuel): FollowTheSpotRoute = with(duel) {
    FollowTheSpotRoute(
        challenger.nickName, challenger.photoPath, challenger.avatarName,
        rival.nickName, rival.photoPath, rival.avatarName,
        showLoser = showLoser
    )
}

private fun tapWarRoute(duel: MiniGameDuel): TapWarRoute = with(duel) {
    TapWarRoute(
        challenger.nickName, challenger.photoPath, challenger.avatarName,
        rival.nickName, rival.photoPath, rival.avatarName,
        showLoser = showLoser
    )
}
