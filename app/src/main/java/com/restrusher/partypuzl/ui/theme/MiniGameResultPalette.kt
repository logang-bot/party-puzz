package com.restrusher.partypuzl.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The colours one kind of mini-game result is painted in. Always dark, like the game scenes. */
@Immutable
data class ResultTone(
    val background: Color,
    val word: Color,
    val flash: Color,
    val badge: Color,
    /** Glow behind the word; null means "use the hero player's own colour". */
    val glow: Color?,
    /** Glow rising from the floor; null means "use the hero player's second colour". */
    val floor: Color?,
)

val ResultWinTone = ResultTone(
    background = Color(0xFF0D1A2B),
    word = Color(0xFFFFE9A8),
    flash = Color(0xFFFFFBD0),
    badge = AccentYellow,
    glow = null,
    floor = null,
)

val ResultLoseTone = ResultTone(
    background = Color(0xFF0B1020),
    word = Color(0xFFCFE4FF),
    flash = Color(0xFFF4FBFF),
    badge = Color(0xFFA9C8FF),
    glow = Color(0xFF4C5FE0),
    floor = Color(0xFF27318F),
)

val ResultTieTone = ResultTone(
    background = Color(0xFF0D1A2B),
    word = Color(0xFFD3F7FB),
    flash = Color.White,
    badge = Color(0xFF8FE9F2),
    glow = BrandTeal,
    floor = BrandTealDeep,
)

val ResultLoserBar = Color(0xFF6D7F8B)
val ResultLoserRing = Color(0xFF5B7CFF)
val ResultScoreCardFill = Color(0xFF0B1F24).copy(alpha = 0.72f)
val ResultConfettiPink = Color(0xFFFF6FB0)

val CrownGold = Color(0xFFFFC93C)
val CrownBand = Color(0xFFFF9F2E)
val CrownOutline = Color(0xFF5A3300)
val CrownPearl = Color(0xFFFFF0A0)
val CrownGem = Color(0xFFFF5B8A)

val RainCloudBody = Color(0xFF8EA3C9)
val RainCloudOutline = Color(0xFF0D1550)
val RainCloudShine = Color(0xFFD5E2F7)
val RainDrop = Color(0xFF9FDCFF)
