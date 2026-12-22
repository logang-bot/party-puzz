package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.FollowTheSpotAccent
import com.restrusher.partypuzl.ui.theme.HotPotatoAccent
import com.restrusher.partypuzl.ui.theme.MiniGameAccent
import com.restrusher.partypuzl.ui.theme.ShapeMasterAccent
import com.restrusher.partypuzl.ui.theme.SimonSaysAccent
import com.restrusher.partypuzl.ui.theme.TapWarAccent

enum class MiniGame(
    @StringRes val nameRes: Int,
    @StringRes val taglineRes: Int,
    @StringRes val summaryRes: Int,
    val accent: MiniGameAccent,
    val minPlayers: Int,
    val isGlobal: Boolean = false
) {
    FOLLOW_THE_SPOT(
        R.string.follow_the_spot, R.string.follow_the_spot_tagline, R.string.follow_the_spot_summary,
        FollowTheSpotAccent, minPlayers = 2
    ),
    HOT_POTATO(
        R.string.hot_potato, R.string.hot_potato_tagline, R.string.hot_potato_summary,
        HotPotatoAccent, minPlayers = 2, isGlobal = true
    ),
    TAP_WAR(
        R.string.tap_war, R.string.tap_war_tagline, R.string.tap_war_summary,
        TapWarAccent, minPlayers = 2
    ),
    SIMON_SAYS(
        R.string.simon_says, R.string.simon_says_tagline, R.string.simon_says_summary,
        SimonSaysAccent, minPlayers = 2, isGlobal = true
    ),
    CIRCLE_MASTER(
        R.string.circle_master, R.string.circle_master_tagline, R.string.circle_master_summary,
        ShapeMasterAccent, minPlayers = 2, isGlobal = true
    )
}
