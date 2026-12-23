package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.views.game.gameScreen.EventCategory

private data class FlourishSpot(val alignment: BiasAlignment, val size: Dp, val alpha: Float)

private val flourishSpots = listOf(
    FlourishSpot(BiasAlignment(-0.8f, -0.84f), 16.dp, 0.35f),
    FlourishSpot(BiasAlignment(0.72f, -0.72f), 22.dp, 0.25f),
    FlourishSpot(BiasAlignment(-0.92f, -0.24f), 14.dp, 0.3f),
    FlourishSpot(BiasAlignment(0.88f, 0.4f), 18.dp, 0.3f),
    FlourishSpot(BiasAlignment(-0.68f, 0.8f), 20.dp, 0.22f),
    FlourishSpot(BiasAlignment(0.6f, 0.68f), 14.dp, 0.3f)
)

/** Faint icons scattered around the outcome, in its own shape and colour. */
@Composable
internal fun OutcomeFlourish(theme: OutcomeTheme, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        flourishSpots.forEach { spot ->
            Icon(
                painter = painterResource(theme.reveal.flourishIconRes),
                contentDescription = null,
                tint = theme.tone,
                modifier = Modifier
                    .align(spot.alignment)
                    .size(spot.size)
                    .alpha(spot.alpha)
            )
        }
    }
}

@Preview(name = "OutcomeFlourish – Light", showBackground = true, widthDp = 360, heightDp = 560)
@Composable
private fun OutcomeFlourishPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { OutcomeFlourishPreviewBody() }
}

@Preview(name = "OutcomeFlourish – Dark", showBackground = true, widthDp = 360, heightDp = 560)
@Composable
private fun OutcomeFlourishDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { OutcomeFlourishPreviewBody() }
}

@Composable
private fun OutcomeFlourishPreviewBody() {
    Box(Modifier.appBackground().fillMaxSize()) {
        OutcomeFlourish(outcomeTheme(OutcomeMode.BAR, EventCategory.REWARD))
    }
}
