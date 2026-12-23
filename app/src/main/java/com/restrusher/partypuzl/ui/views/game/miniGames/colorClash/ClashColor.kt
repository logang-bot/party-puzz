package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.ClashBlueTint
import com.restrusher.partypuzl.ui.theme.ClashGreenTint
import com.restrusher.partypuzl.ui.theme.ClashInkOnGreen
import com.restrusher.partypuzl.ui.theme.ClashInkOnYellow
import com.restrusher.partypuzl.ui.theme.ClashPurpleTint
import com.restrusher.partypuzl.ui.theme.ClashRedTint
import com.restrusher.partypuzl.ui.theme.ClashYellowTint
import com.restrusher.partypuzl.ui.theme.MiniGameAccent

enum class ClashColor(val tint: MiniGameAccent, val ink: Color, @StringRes val nameRes: Int) {
    RED(ClashRedTint, Color.White, R.string.color_clash_red),
    BLUE(ClashBlueTint, Color.White, R.string.color_clash_blue),
    YELLOW(ClashYellowTint, ClashInkOnYellow, R.string.color_clash_yellow),
    GREEN(ClashGreenTint, ClashInkOnGreen, R.string.color_clash_green),
    PURPLE(ClashPurpleTint, Color.White, R.string.color_clash_purple)
}

private val mixedUpPairs = listOf(
    setOf(ClashColor.RED, ClashColor.GREEN),
    setOf(ClashColor.BLUE, ClashColor.PURPLE),
)

/** Whether color-blind players are likely to mistake one for the other. */
internal fun ClashColor.isMixedUpWith(other: ClashColor): Boolean = setOf(this, other) in mixedUpPairs
