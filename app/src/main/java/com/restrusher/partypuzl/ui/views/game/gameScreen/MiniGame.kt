package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.annotation.StringRes
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.ColorClashAccent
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
    COLOR_CLASH(
        R.string.color_clash, R.string.color_clash_tagline, R.string.color_clash_summary,
        ColorClashAccent, minPlayers = 2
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
    SHAPE_MASTER(
        R.string.shape_master, R.string.shape_master_tagline, R.string.shape_master_summary,
        ShapeMasterAccent, minPlayers = 2, isGlobal = true
    )
}
