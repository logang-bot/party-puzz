package com.restrusher.partypuzl.ui.views.game.miniGames.common.duel

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowEllipse
import com.restrusher.partypuzl.ui.views.game.miniGames.common.drawEllipseGlow

/** A player's colour rising from their own edge of the phone. */
@Composable
internal fun DuelHalfGlow(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val stops = arrayOf(0f to color.copy(alpha = 0.36f), 0.55f to color.copy(alpha = 0.11f), 0.82f to Color.Transparent)
        drawEllipseGlow(stops, GlowEllipse(Offset(size.width / 2f, size.height * 1.08f), Size(size.width, size.height * 0.62f)))
    }
}

@Preview(name = "DuelHalfGlow", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369)
@Composable
private fun DuelHalfGlowPreview() {
    DuelHalfGlow(playerTint(0).primary)
}

@Preview(name = "DuelHalfGlow – Dark", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 369, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DuelHalfGlowDarkPreview() {
    DuelHalfGlow(playerTint(1).primary)
}
