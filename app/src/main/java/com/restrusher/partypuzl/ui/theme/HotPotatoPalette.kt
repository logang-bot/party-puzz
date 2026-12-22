package com.restrusher.partypuzl.ui.theme

import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────
// Hot Potato's scene — theme invariant and always dark. The pairs are the potato at its
// calmest and at its hottest; the scene mixes them by heat.
// ─────────────────────────────────────────────────────────────

val PotatoCalmTop = Color(0xFFDBA46A)
val PotatoCalmBottom = Color(0xFF8E5B36)
val PotatoHotTop = Color(0xFFFF8A3A)
val PotatoHotBottom = Color(0xFFD12E1C)
val PotatoBurntTop = Color(0xFF5A4A43)
val PotatoBurntBottom = Color(0xFF1B1412)
val PotatoSpots = Color(0xFF3C1E0F).copy(alpha = 0.4f)
val PotatoCrack = Color(0xFFFFE08A)
val PotatoBurntCrack = Color.Black.copy(alpha = 0.55f)
val PotatoCalmGlow = Color(0xFFFFBE46)
val PotatoHotGlow = Color(0xFFFF5046)

val FuseCord = Color(0xFF4A2C17)
val FuseStrand = Color(0xFFD8B27A)
val FuseHalo = Color(0xFFFFAA3C).copy(alpha = 0.3f)
val FuseFlame = Color(0xFFFFB02E)
val FuseCore = Color(0xFFFFF6C8)

val HeatAmber = Color(0xFFFF9646).copy(alpha = 0.55f)
val HeatRed = Color(0xFFFF3C28).copy(alpha = 0.75f)
val HeatVignette = Color(0xFF6E0814).copy(alpha = 0.6f)
val HeatAlarm = Color(0xFFFF2828).copy(alpha = 0.7f)
val FlameCore = Color(0xFFFFF1A8)
val FlameMid = Color(0xFFFFB347)
val FlameEdge = Color(0xFFFF5B30)
val Ember = Color(0xFFFFCF5A)
val EmberGlow = Color(0xFFFF781E)

val BlastCore = Color(0xFFFFF4BE).copy(alpha = 0.95f)
val BlastEdge = Color(0xFFFFA03C).copy(alpha = 0.4f)
val DebrisChunkLight = Color(0xFFF1C58A)
val DebrisChunk = Color(0xFFA86A3A)
val DebrisChunkDark = Color(0xFF6B3F1F)
val DebrisCrumb = Color(0xFFE6B97A)
val SmokeCore = Color(0xFF4E423E).copy(alpha = 0.8f)
val SmokeEdge = Color(0xFF2C2422).copy(alpha = 0.38f)

val Soot = Color(0xFF140C0A)
val BurnHalo = Color(0xFFFF5A28)

/** The BOOM screen, in the same terms as the shared results' tones. */
val HotPotatoBoomTone = ResultTone(
    background = Color(0xFF120C0B),
    word = Color(0xFFFFD9B8),
    flash = Color.White,
    badge = Color(0xFFFF9A6B),
    glow = Color(0xFFFF6A2A),
    floor = Color(0xFF82180A),
)
