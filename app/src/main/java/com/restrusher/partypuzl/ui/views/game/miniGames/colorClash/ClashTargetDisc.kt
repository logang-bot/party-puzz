package com.restrusher.partypuzl.ui.views.game.miniGames.colorClash

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.ui.theme.MiniGameSceneBase
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.keyframes
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock

private const val BOOP_SECONDS = 0.22f

/** The color to tap, drawn like the dots so it reads the same from both sides. Dark until the first [round]. */
@Composable
internal fun ClashTargetDisc(round: ClashRound?, animate: Boolean, modifier: Modifier = Modifier) {
    val label = round?.let { stringResource(R.string.color_clash_tap_color, stringResource(it.target.nameRes)) }
    val spoken = if (label == null) Modifier else Modifier.semantics {
        liveRegion = LiveRegionMode.Polite
        contentDescription = label
    }
    key(round?.id) {
        val clock = rememberSceneClock(BOOP_SECONDS, frozen = !animate)
        Canvas(
            modifier.then(spoken).requiredSize(128.dp).graphicsLayer {
                val scale = keyframes(easeOut(clock.progress(0f, BOOP_SECONDS)), 0f to 0.82f, 0.6f to 1.08f, 1f to 1f)
                scaleX = scale
                scaleY = scale
            }
        ) { drawDisc(round?.target) }
    }
}

private fun DrawScope.drawDisc(target: ClashColor?) {
    val outer = size.minDimension / 2f
    target?.let { drawClashGlow(it, center, outer, reach = 1.45f) }
    drawCircle(MiniGameSceneBase, outer)
    target?.let { drawClashDot(it, center, outer - 5.dp.toPx()) }
}

@Preview(name = "ClashTargetDisc", showBackground = true, backgroundColor = 0xFF0B1F24)
@Composable
private fun ClashTargetDiscPreview() {
    Box(Modifier.padding(40.dp)) { ClashTargetDisc(previewClashRound, animate = false) }
}

@Preview(name = "ClashTargetDisc – Dark, yellow", showBackground = true, backgroundColor = 0xFF0B1F24, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ClashTargetDiscDarkPreview() {
    Box(Modifier.padding(40.dp)) { ClashTargetDisc(previewClashRound.copy(target = ClashColor.YELLOW), animate = false) }
}
