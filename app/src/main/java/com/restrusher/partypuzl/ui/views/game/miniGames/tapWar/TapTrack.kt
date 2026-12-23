package com.restrusher.partypuzl.ui.views.game.miniGames.tapWar

import android.content.res.Configuration
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.theme.PlayerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.duel.DuelSeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val MARKER_MOVE_MS = 90
private const val RING_SECONDS = 0.6f
private val TrackInset = 68.dp
private val TrackHeight = 16.dp
private val MarkerRadius = 20.dp
private val MarkerRim = 5.dp

/** Where the marker is when it is all the way over, from the end of the band. */
private val MarkerInset = 84.dp

/**
 * The tug of war. Each side of the marker has its player's colour, the bottom one's on the left,
 * so the longer colour is winning. A ring bursts from the marker when someone wins.
 */
@Composable
internal fun TapTrack(state: TapWarState, tints: Map<DuelSeat, PlayerTint>, motion: TapMotion, modifier: Modifier = Modifier) {
    val lead by animateFloatAsState(state.lead, tween(MARKER_MOVE_MS, easing = LinearOutSlowInEasing), label = "lead")
    val leader = DuelSeat.entries.firstOrNull { state.leadOf(it) > 0f }
    val glow = leader?.let { tints.getValue(it).primary } ?: Color.White
    val bursts = state.winner != null && motion.animate
    Canvas(modifier.fillMaxSize()) {
        val reach = size.width / 2f - MarkerInset.toPx()
        val marker = Offset(center.x + lead * reach, center.y)
        drawTrack(tints, marker.x)
        drawMarker(marker, glow)
        if (bursts) drawWinRing(marker, easeOut(motion.ending.progress(0f, RING_SECONDS)))
    }
}

private fun DrawScope.drawTrack(tints: Map<DuelSeat, PlayerTint>, markerX: Float) {
    val corner = CornerRadius(TrackHeight.toPx() / 2f)
    val start = Offset(TrackInset.toPx(), center.y - TrackHeight.toPx() / 2f)
    val track = Size(size.width - 2f * TrackInset.toPx(), TrackHeight.toPx())
    val tick = 2.dp.toPx()
    drawRoundRect(tints.getValue(DuelSeat.TOP).primary, start, track, corner)
    clipRect(right = markerX) { drawRoundRect(tints.getValue(DuelSeat.BOTTOM).primary, start, track, corner) }
    drawRect(MiniGameSceneBase.copy(alpha = 0.55f), Offset(center.x - tick / 2f, start.y), Size(tick, track.height))
}

private fun DrawScope.drawMarker(at: Offset, glow: Color) {
    val radius = MarkerRadius.toPx()
    val halo = radius + 24.dp.toPx()
    drawCircle(Brush.radialGradient(radius / halo to glow.copy(alpha = 0.8f), 1f to glow.copy(alpha = 0f), center = at, radius = halo), halo, at)
    drawCircle(MiniGameSceneBase, radius, at)
    drawCircle(Color.White, radius - MarkerRim.toPx(), at)
}

private fun DrawScope.drawWinRing(at: Offset, progress: Float) {
    val growth = (0.5f + 3.7f * progress) * density
    drawCircle(Color.White.copy(alpha = 1f - progress), 27.5f * growth, at, style = Stroke(5f * growth))
}

@Preview(name = "TapTrack", showBackground = true, backgroundColor = 0xFF1D4A55, widthDp = 396, heightDp = 80)
@Composable
private fun TapTrackPreview() {
    TapTrack(previewTapState, previewTapTints, TapMotion(rememberSceneClock(1f), animate = true))
}

@Preview(name = "TapTrack – Dark, just won", showBackground = true, backgroundColor = 0xFF1D4A55, widthDp = 396, heightDp = 200, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TapTrackDarkPreview() {
    TapTrack(previewTapOver, previewTapTints, TapMotion(rememberSceneClock(0.1f, frozen = true), animate = true))
}
