package com.restrusher.partypuzl.ui.views.game.miniGames.shapeMaster

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.BrandTeal
import com.restrusher.partypuzl.ui.theme.ShapeGoodVerdict
import com.restrusher.partypuzl.ui.theme.ShapePoorVerdict
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.AccentPillButton
import com.restrusher.partypuzl.ui.views.game.miniGames.common.GlowPill
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.introPreviewPlayers
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** From lifting the finger until the button is up. */
internal const val SHAPE_SCORED_SECONDS = 1.3f

private const val COUNT_SECONDS = 0.9f

/** The score counting up under the drawing, then the verdict and the way on: to [next], or to the results when there is nobody left. */
@Composable
internal fun ShapeScoredOverlay(percent: Int, glow: Color, next: Player?, clock: SceneClock, onPass: () -> Unit, modifier: Modifier = Modifier) {
    val verdict = shapeVerdict(percent)
    val counted by remember(clock) { derivedStateOf { clock.seconds >= COUNT_SECONDS } }
    Box(modifier.fillMaxSize()) {
        CountingScore(percent, glow, clock, Modifier.align(Alignment.TopCenter).offset(y = 558.dp))
        GlowPill(
            text = stringResource(verdict.textRes()),
            iconRes = R.drawable.ic_deal_sticky_sparkle,
            color = if (verdict <= ShapeVerdict.GOOD) ShapeGoodVerdict else ShapePoorVerdict,
            modifier = Modifier.align(Alignment.TopCenter).offset(y = 662.dp).riseIn(clock, COUNT_SECONDS)
        )
        if (counted) {
            AccentPillButton(
                text = next?.let { stringResource(R.string.mini_game_pass_to, it.nickName.substringBefore(" ")) }
                    ?: stringResource(R.string.shape_master_see_loser),
                color = BrandTeal,
                onClick = onPass,
                trailingIconRes = R.drawable.ic_keyboard_arrow_right,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
                    .riseIn(clock, COUNT_SECONDS)
            )
        }
    }
}

@Composable
private fun CountingScore(percent: Int, glow: Color, clock: SceneClock, modifier: Modifier = Modifier) {
    val count by remember(clock, percent) { derivedStateOf { (percent * easeOut(clock.progress(0f, COUNT_SECONDS))).roundToInt() } }
    val spoken = stringResource(R.string.shape_master_percent, percent)
    Text(
        text = buildAnnotatedString {
            append(count.toString())
            withStyle(SpanStyle(fontSize = 46.sp)) { append("%") }
        },
        style = TextStyle(fontFamily = displayFontFamily, fontSize = 84.sp, lineHeight = 1.1.em, color = Color.White, shadow = Shadow(glow, blurRadius = 68f)),
        modifier = modifier
            .graphicsLayer {
                val bump = 1f + sin(clock.progress(COUNT_SECONDS, 0.35f) * PI).toFloat() * 0.14f
                scaleX = bump
                scaleY = bump
            }
            .clearAndSetSemantics {
                contentDescription = spoken
                liveRegion = LiveRegionMode.Polite
            }
    )
}

@Preview(name = "ShapeScoredOverlay – High", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 818)
@Composable
private fun ShapeScoredOverlayPreview() {
    ShapeScoredOverlay(96, playerTint(0).primary, introPreviewPlayers[1], rememberSceneClock(2f, frozen = true), {})
}

@Preview(name = "ShapeScoredOverlay – Dark, low and last", showBackground = true, backgroundColor = 0xFF0B1F24, widthDp = 396, heightDp = 818, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ShapeScoredOverlayDarkPreview() {
    ShapeScoredOverlay(38, playerTint(1).primary, null, rememberSceneClock(2f, frozen = true), {})
}
