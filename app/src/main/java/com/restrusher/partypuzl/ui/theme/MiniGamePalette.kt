package com.restrusher.partypuzl.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ─────────────────────────────────────────────────────────────
// Mini-game palette — theme invariant, from the Minigames page of the
// "Improved partypuzz" design. Game scenes are always dark; only the intro
// screen has a light variant.
// ─────────────────────────────────────────────────────────────

@Immutable
data class MiniGameAccent(val primary: Color, val secondary: Color)

val TapWarAccent = MiniGameAccent(Color(0xFFD9F27A), BrandTeal)
val ShapeMasterAccent = MiniGameAccent(BrandTeal, BrandTealSoft)
val SimonSaysAccent = MiniGameAccent(AccentViolet, AccentSky)
val HotPotatoAccent = MiniGameAccent(AccentCoral, AccentYellow)
val ColorClashAccent = MiniGameAccent(Color(0xFFFF6B8A), Color(0xFF2468E8))

val MiniGameSceneBase = Color(0xFF0B1F24)
val MiniGameSceneRaised = Color(0xFF0F2A30)
val MiniGameSceneLine = Color.White.copy(alpha = 0.16f)
val MiniGameSceneInk = Color(0xFFF1F7F8)
val MiniGameSceneInkSoft = Color(0xFFC5D3D6)
val MiniGameSceneInkMuted = Color(0xFF8AA0A5)

val MiniGameIntroLightMid = Color(0xFFFFF5E6)
val MiniGameIntroLightEnd = Color(0xFFFFE6D6)

/** Tile behind the intro art; the same in both themes so the art reads the same. */
val MiniGameArtTile = Color(0xFF0F2A30)
val MiniGameArtPanel = Color(0xFF0B1F24)

/** The far ends of the two halves in Tap War's art, rival's and own. */
val TapWarArtRivalEdge = Color(0xFF6FE0EC)
val TapWarArtRivalDeep = Color(0xFF1B7F8E)
val TapWarArtOwnDeep = Color(0xFF8FB83A)

val PotatoSkin = Color(0xFFC9905A)
val PotatoSkinHighlight = Color(0xFFE0AA72)
val PotatoEye = Color(0xFF8A5A33)
val PotatoFuse = Color(0xFFC5D3D6)

val ShapeCircleTint = MiniGameAccent(Color(0xFF7FE3D0), BrandTeal)
val ShapeSquareTint = MiniGameAccent(Color(0xFFFFC56B), AccentCoral)
val ShapeTriangleTint = MiniGameAccent(Color(0xFFC8F08A), Color(0xFF2FC4A3))
val ShapeHeartTint = MiniGameAccent(Color(0xFFFF9AB5), Color(0xFFFF3D6E))
val ShapeStarTint = MiniGameAccent(Color(0xFFFFF0A0), Color(0xFFFFB02E))
val ShapeHexagonTint = MiniGameAccent(Color(0xFFFFB5D6), Color(0xFFFF6FB0))
val ShapeDiamondTint = MiniGameAccent(Color(0xFF9FDCFF), Color(0xFF5B7CFF))
val ShapeBoltTint = MiniGameAccent(Color(0xFFD6C6FF), AccentViolet)
val ShapeDeadTint = MiniGameAccent(Color(0xFF7B8794), Color(0xFF3B4654))

val SimonGreenTint = MiniGameAccent(Color(0xFF8DF0A8), Color(0xFF1FA866))
val SimonRedTint = MiniGameAccent(Color(0xFFFF9D92), Color(0xFFF23A52))
val SimonBlueTint = MiniGameAccent(Color(0xFF93D4FF), Color(0xFF2F7DF0))
val SimonYellowTint = MiniGameAccent(Color(0xFFFFF09A), Color(0xFFFFB01F))
