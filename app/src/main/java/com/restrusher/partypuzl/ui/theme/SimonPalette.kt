package com.restrusher.partypuzl.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** One Simon Says tile's gradients: [bright] when lit, [mid] while it can be tapped, [dim] while the colours play. */
@Immutable
data class SimonTileTones(val bright: MiniGameAccent, val mid: MiniGameAccent, val dim: MiniGameAccent)

/** Green, red, blue and yellow, in the order the tiles are laid out. */
val SimonTiles = listOf(
    SimonTileTones(SimonGreenTint, MiniGameAccent(Color(0xFF43B87A), Color(0xFF1B7F55)), MiniGameAccent(Color(0xFF123D31), Color(0xFF0E3029))),
    SimonTileTones(SimonRedTint, MiniGameAccent(Color(0xFFDD5C62), Color(0xFFA52A40)), MiniGameAccent(Color(0xFF472029), Color(0xFF351A24))),
    SimonTileTones(SimonBlueTint, MiniGameAccent(Color(0xFF4A96DC), Color(0xFF2259AE)), MiniGameAccent(Color(0xFF12385A), Color(0xFF0F2B45))),
    SimonTileTones(SimonYellowTint, MiniGameAccent(Color(0xFFDCB544), Color(0xFFA97A18)), MiniGameAccent(Color(0xFF47401C), Color(0xFF363218))),
)

/** How a turn that ended paints the scene: the [mark] behind the tiles, over a [backdrop], under a [glow] of the mark's colour. */
@Immutable
data class SimonMarkTone(val mark: Color, val backdrop: Color, val glow: Float)

val SimonCorrectTone = SimonMarkTone(mark = Color(0xFF4DFFAE), backdrop = Color(0xFF06261F), glow = 0.22f)
val SimonWrongTone = SimonMarkTone(mark = Color(0xFFFF2F48), backdrop = Color(0xFF1D0A14), glow = 0.4f)

val SimonCorrectText = AccentYellow
val SimonWrongText = Color(0xFFFFB3B3)
