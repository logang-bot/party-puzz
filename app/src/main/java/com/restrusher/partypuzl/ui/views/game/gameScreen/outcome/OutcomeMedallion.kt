package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.theme.appColors
import com.restrusher.partypuzl.ui.views.game.gameScreen.EventCategory

private const val POP_MS = 500
private const val POP_PEAK_MS = 300
private const val POP_START_SCALE = 0.6f
private const val POP_PEAK_SCALE = 1.08f
private const val POP_START_TILT = -8f
private const val POP_PEAK_TILT = 3f

/** The gradient badge that lands with the outcome, overshooting and tilting as it settles. */
@Composable
internal fun OutcomeMedallion(theme: OutcomeTheme, modifier: Modifier = Modifier) {
    val scale = remember { Animatable(POP_START_SCALE) }
    val tilt = remember { Animatable(POP_START_TILT) }
    LaunchedEffect(Unit) { scale.popTo(end = 1f, peak = POP_PEAK_SCALE) }
    LaunchedEffect(Unit) { tilt.popTo(end = 0f, peak = POP_PEAK_TILT) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                rotationZ = tilt.value
            }
            .size(92.dp)
            .shadow(
                elevation = 18.dp,
                shape = CircleShape,
                ambientColor = theme.tone,
                spotColor = theme.tone
            )
            .background(Brush.linearGradient(theme.gradient), CircleShape)
    ) {
        Icon(
            painter = painterResource(theme.reveal.iconRes),
            contentDescription = null,
            tint = MaterialTheme.appColors.onAccentSurface,
            modifier = Modifier.size(42.dp)
        )
    }
}

private suspend fun Animatable<Float, *>.popTo(end: Float, peak: Float) {
    animateTo(
        targetValue = end,
        animationSpec = keyframes {
            durationMillis = POP_MS
            peak at POP_PEAK_MS
        }
    )
}

@Preview(name = "OutcomeMedallion – Light", showBackground = true, widthDp = 360, heightDp = 200)
@Composable
private fun OutcomeMedallionPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { OutcomeMedallionPreviewBody() }
}

@Preview(name = "OutcomeMedallion – Dark", showBackground = true, widthDp = 360, heightDp = 200)
@Composable
private fun OutcomeMedallionDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { OutcomeMedallionPreviewBody() }
}

@Composable
private fun OutcomeMedallionPreviewBody() {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.appBackground().fillMaxSize()) {
        OutcomeMedallion(outcomeTheme(OutcomeMode.COUPLES, EventCategory.REWARD))
    }
}
