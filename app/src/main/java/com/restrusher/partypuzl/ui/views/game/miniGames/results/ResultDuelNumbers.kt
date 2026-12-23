package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.ResultLoserRipple
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ScoreRowDimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn

private const val COUNT_SECONDS = 0.6f
private const val FIRST_SIDE_START = 1.2f
private const val SIDE_STAGGER = 0.1f

/** Both sides of a duel as numbers that count up. No bars, as a duel has no maximum. Level sides look the same. */
@Composable
internal fun ResultDuelNumbers(scores: ResultDetails.Scores, clock: SceneClock, modifier: Modifier = Modifier) {
    val unit = stringResource(scores.unitRes)
    val gap = if (scores.rows.any { it.value > 99 }) 22.dp else 30.dp
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(horizontal = 14.dp).height(104.dp).riseIn(clock, 1.1f)
    ) {
        scores.rows.forEachIndexed { index, row ->
            val start = FIRST_SIDE_START + index * SIDE_STAGGER
            Row(
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).clearAndSetSemantics {
                    contentDescription = "${row.player.player.nickName}: ${row.value} $unit"
                }
            ) {
                RippledPhoto(row, clock, start)
                CountedScore(row, unit, clock, start)
            }
        }
    }
}

@Composable
private fun RippledPhoto(row: ScoreRow, clock: SceneClock, start: Float) {
    val color = if (row.isLeader) row.player.tint.primary else ResultLoserRipple
    Box(contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(48.dp)) {
            repeat(2) { ring -> drawRipple(ring, color, easeOut(clock.progress(start + ring * 0.12f, 0.5f))) }
        }
        CirclePlayerAvatar(row.player.player, 48.dp, if (row.isLeader) Modifier else Modifier.dimmed(ScoreRowDimming))
    }
}

/** The tap splash round a photo: ring 0 sits 10 dp out, ring 1 another 11 dp and half as strong. */
private fun DrawScope.drawRipple(ring: Int, color: Color, progress: Float) {
    val radius = size.minDimension / 2f + (9 + ring * 11).dp.toPx()
    val strength = if (ring == 0) 0.5f else 0.25f
    drawCircle(color.copy(alpha = strength * progress), radius * (0.4f + 0.6f * progress), style = Stroke(2.dp.toPx()))
}

@Composable
private fun CountedScore(row: ScoreRow, unit: String, clock: SceneClock, start: Float) {
    val shown by remember(row.value) { derivedStateOf { countedUpTo(row.value, clock.progress(start, COUNT_SECONDS)) } }
    val number = TextStyle(
        fontFamily = bodyFontFamily,
        fontSize = if (row.isLeader) 60.sp else 46.sp,
        color = if (row.isLeader) Color.White else MiniGameSceneInkSoft
    )
    Column(modifier = Modifier.widthIn(min = 56.dp)) {
        Text(text = shown.toString(), style = number, maxLines = 1, softWrap = false)
        Text(
            text = unit,
            style = TextStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.18.em, color = MiniGameSceneInkSoft),
            maxLines = 1,
            softWrap = false
        )
    }
}

/** The number on show at [progress], slowing down as it nears [total]: total · (1 − (1 − p)²). */
internal fun countedUpTo(total: Int, progress: Float): Int {
    val left = 1f - progress
    return Math.round(total * (1f - left * left))
}

@Preview(name = "ResultDuelNumbers", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 396)
@Composable
private fun ResultDuelNumbersPreview() {
    ResultDuelNumbers(previewWinSpec.details as ResultDetails.Scores, rememberSceneClock(2.2f, frozen = true))
}

@Preview(name = "ResultDuelNumbers – Dark, tie", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 396, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultDuelNumbersDarkPreview() {
    ResultDuelNumbers(previewTieSpec.details as ResultDetails.Scores, rememberSceneClock(2.2f, frozen = true))
}
