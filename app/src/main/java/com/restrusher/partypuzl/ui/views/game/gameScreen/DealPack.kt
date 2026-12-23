package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.annotation.DrawableRes
import com.restrusher.partypuzl.data.models.PackAccent
import com.restrusher.partypuzl.ui.views.gameConfig.PackLabel

/** The pack behind the prompt on screen, looking the way it does in the setup screen's list. */
data class DealPack(
    val name: PackLabel,
    @DrawableRes val iconRes: Int,
    val accent: PackAccent
)
