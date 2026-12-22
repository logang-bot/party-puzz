package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.ResultWinTone
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRingSet
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ShockRings
import com.restrusher.partypuzl.ui.views.game.miniGames.common.glowIn
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.slamIn

/** Height of the band the word sits in; the word's centre is [HEADLINE_CENTER_Y] down it. */
internal val HeadlineHeight = 218.dp
internal val HEADLINE_CENTER_Y = 122.dp

/**
 * The big word ("Winner!", "Oops!", "Tie!") slamming in over a soft glow, with the entrance
 * rings bursting out behind it unless [showRings] is off.
 */
@Composable
internal fun ResultHeadline(
    word: String,
    colors: HeadlineColors,
    clock: SceneClock,
    modifier: Modifier = Modifier,
    animate: Boolean = true,
    showRings: Boolean = true
) {
    Box(modifier = modifier.fillMaxWidth().height(HeadlineHeight)) {
        HeadlineGlow(colors.glow, clock, animate, Modifier.align(Alignment.TopCenter).offset(y = HEADLINE_CENTER_Y - 210.dp))
        if (showRings) {
            val rings = ShockRingSet(listOf(Color.White, colors.glow), start = 0.04f, stagger = 0.09f, firstWidth = 6.dp)
            ShockRings(rings, clock, Modifier.align(Alignment.TopCenter).offset(y = HEADLINE_CENTER_Y - 60.dp))
        }
        Text(
            text = word,
            style = TextStyle(
                fontFamily = displayFontFamily,
                fontSize = 88.sp,
                lineHeight = 1.1.em,
                letterSpacing = 0.01.em,
                color = colors.word,
                textAlign = TextAlign.Center,
                shadow = Shadow(color = colors.glow, blurRadius = 60f),
            ),
            maxLines = 1,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = HEADLINE_CENTER_Y - 48.dp)
                .slamIn(clock, SceneBeat(0.13f, 0.55f))
        )
        if (colors.burst.isNotEmpty()) {
            ResultBurst(colors.burst, clock, Modifier.align(Alignment.TopCenter).offset(y = HEADLINE_CENTER_Y))
        }
    }
}

/** The word's colour, the glow behind it, and the confetti thrown out on a win (empty for none). */
internal data class HeadlineColors(val word: Color, val glow: Color, val burst: List<Color> = emptyList())

@Composable
private fun HeadlineGlow(color: Color, clock: SceneClock, animate: Boolean, modifier: Modifier) {
    val seconds by rememberAmbientSeconds(animate)
    Box(
        modifier = modifier
            .requiredSize(420.dp)
            .glowIn(clock, SceneBeat(0.08f, 0.5f))
            .graphicsLayer { alpha = if (animate) throb(seconds) else 1f }
            .background(
                Brush.radialGradient(
                    0f to color.copy(alpha = 0.55f),
                    0.38f to color.copy(alpha = 0.28f),
                    0.7f to Color.Transparent,
                )
            )
    )
}

/** The CSS `hp-throb` loop, stretched to 2.8 s: opacity 0.5 → 1 → 0.5. */
private fun throb(seconds: Float): Float {
    return keyframes(loopPhase(seconds, 2.8f), 0f to 0.5f, 0.5f to 1f, 1f to 0.5f)
}

@Preview(name = "ResultHeadline", showBackground = true, backgroundColor = 0xFF0D1A2B)
@Composable
private fun ResultHeadlinePreview() {
    ResultHeadline("Winner!", HeadlineColors(ResultWinTone.word, Color(0xFFA58BFF)), rememberSceneClock(2.2f, frozen = true), animate = false)
}

@Preview(name = "ResultHeadline – Dark", showBackground = true, backgroundColor = 0xFF0B1020, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultHeadlineDarkPreview() {
    ResultHeadline("Oops!", HeadlineColors(Color(0xFFCFE4FF), Color(0xFF4C5FE0)), rememberSceneClock(2.2f, frozen = true), animate = false)
}
