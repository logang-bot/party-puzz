package com.restrusher.partypuzl.ui.views.game.miniGames.simonSays

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.BrandInk
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.theme.SimonCorrectTone
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.loopPhase

internal val SimonHubSize = 124.dp

private const val RIPPLE_SECONDS = 1.6f

/** The circle between the tiles: the Start button, then how far along the colours are, then "Correct". */
@Composable
internal fun SimonHub(state: SimonSaysState, tint: PlayerTint, seconds: () -> Float, onStart: () -> Unit, modifier: Modifier = Modifier) {
    if (state.phase == SimonSaysPhase.READY) StartHub(tint, seconds, onStart, modifier) else CountHub(state, tint, modifier)
}

@Composable
private fun StartHub(tint: PlayerTint, seconds: () -> Float, onStart: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .size(SimonHubSize)
            .drawBehind { drawStartGlow(tint, loopPhase(seconds(), RIPPLE_SECONDS)) }
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(tint.primary, tint.secondary)))
            .clickable(role = Role.Button, onClick = onStart)
    ) {
        Icon(painterResource(R.drawable.ic_play_arrow), contentDescription = null, tint = BrandInk, modifier = Modifier.size(42.dp))
        HubLabel(stringResource(R.string.start), BrandInk, FontWeight.Bold)
    }
}

/** A soft halo, and a ring that leaves the button and fades as it grows by 40%. */
private fun DrawScope.drawStartGlow(tint: PlayerTint, ripple: Float) {
    val halo = size.minDimension * 0.78f
    drawCircle(Brush.radialGradient(0.6f to tint.primary.copy(alpha = 0.6f), 1f to Color.Transparent, center = center, radius = halo), halo)
    val radius = size.minDimension / 2f * (1f + 0.4f * ripple)
    drawCircle(tint.primary.copy(alpha = 0.8f * (1f - ripple)), radius, style = Stroke(3.dp.toPx()))
}

@Composable
private fun CountHub(state: SimonSaysState, tint: PlayerTint, modifier: Modifier = Modifier) {
    val cleared = state.phase == SimonSaysPhase.CLEAR
    val ring = when (state.phase) {
        SimonSaysPhase.WATCH -> Color.White
        SimonSaysPhase.CLEAR -> SimonCorrectTone.mark
        else -> tint.primary
    }
    Box(contentAlignment = Alignment.Center, modifier = modifier.size(SimonHubSize).background(MiniGameSceneBase, CircleShape)) {
        Canvas(Modifier.fillMaxSize()) { drawProgressRing(ring, if (cleared) 1f else state.done / state.round.toFloat()) }
        when (state.phase) {
            SimonSaysPhase.WATCH -> WatchLabel()
            SimonSaysPhase.CLEAR -> HubNumber(stringResource(R.string.simon_says_correct), 25.sp)
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HubNumber(state.done.toString(), 46.sp)
                HubLabel(stringResource(R.string.simon_says_of, state.round), MiniGameSceneInkSoft)
            }
        }
    }
}

private fun DrawScope.drawProgressRing(color: Color, progress: Float) {
    val stroke = Stroke(7.dp.toPx(), cap = StrokeCap.Round)
    val inset = 6.dp.toPx()
    drawCircle(Color.White.copy(alpha = 0.12f), size.minDimension / 2f - inset, style = stroke)
    if (progress <= 0f) return
    val arcSize = size.copy(width = size.width - 2 * inset, height = size.height - 2 * inset)
    drawArc(color, -90f, 360f * progress, useCenter = false, topLeft = Offset(inset, inset), size = arcSize, style = stroke)
}

@Composable
private fun WatchLabel() {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(Modifier.size(44.dp, 30.dp)) { scale(density, Offset.Zero) { drawEye() } }
        HubLabel(stringResource(R.string.simon_says_watch), Color.White)
    }
}

private fun DrawScope.drawEye() {
    val lids = Path().apply {
        moveTo(2f, 15f)
        quadraticTo(22f, -11f, 42f, 15f)
        quadraticTo(22f, 41f, 2f, 15f)
        close()
    }
    drawPath(lids, Color.White)
    drawCircle(MiniGameSceneBase, 8f, Offset(22f, 15f))
    drawCircle(Color.White, 2.6f, Offset(25f, 12f))
}

@Composable
private fun HubNumber(text: String, size: TextUnit) {
    Text(text = text, maxLines = 1, style = TextStyle(fontFamily = displayFontFamily, fontSize = size, lineHeight = 1.em, color = Color.White))
}

@Composable
private fun HubLabel(text: String, color: Color, weight: FontWeight = FontWeight.Normal) {
    Text(
        text = text.uppercase(),
        maxLines = 1,
        style = TextStyle(fontFamily = bodyFontFamily, fontSize = 13.sp, fontWeight = weight, letterSpacing = 0.12.em, color = color)
    )
}

@Composable
private fun SimonHubPreviewRow(states: List<SimonSaysState>) {
    Row(horizontalArrangement = Arrangement.spacedBy(32.dp), modifier = Modifier.padding(32.dp)) {
        states.forEach { SimonHub(it, playerTint(0), { 0.5f }, {}) }
    }
}

@Preview(name = "SimonHub – Start, watch", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun SimonHubPreview() {
    SimonHubPreviewRow(listOf(previewSimonState, previewSimonState.copy(phase = SimonSaysPhase.WATCH, done = 3)))
}

@Preview(name = "SimonHub – Dark, turn, correct", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SimonHubDarkPreview() {
    SimonHubPreviewRow(listOf(previewSimonState.copy(phase = SimonSaysPhase.TURN, done = 2), previewSimonState.copy(phase = SimonSaysPhase.CLEAR, done = 4)))
}
