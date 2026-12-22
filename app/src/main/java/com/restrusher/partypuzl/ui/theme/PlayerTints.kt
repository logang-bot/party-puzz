package com.restrusher.partypuzl.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The colour a player's turn paints the mini-game scene with. Cool hues on purpose,
 * so a player's colour never fights the "heat" colours of Hot Potato.
 */
@Immutable
data class PlayerTint(val primary: Color, val secondary: Color)

private val playerTints = listOf(
    PlayerTint(Color(0xFFA58BFF), Color(0xFFFF5B8A)),
    PlayerTint(Color(0xFF5EC1FF), Color(0xFF2EB6C6)),
    PlayerTint(Color(0xFFA8E063), Color(0xFF2FC4A3)),
    PlayerTint(Color(0xFFFF6FB0), Color(0xFFFFD25A)),
    PlayerTint(Color(0xFF7FE3D0), Color(0xFF5EC1FF)),
)

fun playerTint(index: Int): PlayerTint = playerTints[Math.floorMod(index, playerTints.size)]
