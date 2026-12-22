package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.ui.theme.MiniGameSceneInkSoft
import com.restrusher.partypuzl.ui.theme.MiniGameSceneLine
import com.restrusher.partypuzl.ui.theme.ResultLoserBar
import com.restrusher.partypuzl.ui.theme.ResultScoreCardFill
import com.restrusher.partypuzl.ui.theme.bodyFontFamily
import com.restrusher.partypuzl.ui.theme.displayFontFamily
import com.restrusher.partypuzl.ui.views.game.miniGames.common.CirclePlayerAvatar
import com.restrusher.partypuzl.ui.views.game.miniGames.common.ScoreRowDimming
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dimmed
import com.restrusher.partypuzl.ui.views.game.miniGames.common.easeOut
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn

/** The leader's bar fills this much of the track, as in the design's 142-of-150. */
private const val LEADER_FILL = 0.95f

/** Both sides of a duel as growing bars, so the other result is never a mystery. */
@Composable
internal fun ResultScoreCard(scores: ResultDetails.Scores, clock: SceneClock, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(20.dp)
    val top = scores.rows.maxOf { it.value }.coerceAtLeast(1)
    val unit = stringResource(scores.unitRes)
    Column(
        verticalArrangement = Arrangement.spacedBy(9.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .riseIn(clock, 1.1f)
            .background(ResultScoreCardFill, shape)
            .border(1.dp, MiniGameSceneLine, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        scores.rows.forEachIndexed { index, row ->
            ScoreBarRow(row, LEADER_FILL * row.value / top, unit, clock, 1.25f + index * 0.1f)
        }
    }
}

@Composable
private fun ScoreBarRow(row: ScoreRow, fill: Float, unit: String, clock: SceneClock, start: Float) {
    val (c, c2) = row.player.tint
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        val avatar = if (row.isLeader) Modifier else Modifier.dimmed(ScoreRowDimming)
        CirclePlayerAvatar(player = row.player.player, size = 32.dp, modifier = avatar)
        Box(
            modifier = Modifier
                .weight(1f)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.White.copy(alpha = 0.09f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fill)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = easeOut(clock.progress(start, 0.6f))
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    }
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (row.isLeader) Brush.horizontalGradient(listOf(c2, c)) else Brush.linearGradient(listOf(ResultLoserBar, ResultLoserBar)))
            )
        }
        Text(
            text = buildAnnotatedString {
                append(row.value.toString())
                withStyle(SpanStyle(fontFamily = bodyFontFamily, fontSize = 12.sp, letterSpacing = 0.1.em, color = MiniGameSceneInkSoft)) {
                    append(" $unit")
                }
            },
            fontFamily = displayFontFamily,
            fontSize = 21.sp,
            color = if (row.isLeader) Color.White else MiniGameSceneInkSoft,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.widthIn(min = 70.dp)
        )
    }
}

@Preview(name = "ResultScoreCard", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 400)
@Composable
private fun ResultScoreCardPreview() {
    ResultScoreCard(previewWinSpec.details as ResultDetails.Scores, rememberSceneClock(2.2f, frozen = true))
}

@Preview(name = "ResultScoreCard – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultScoreCardDarkPreview() {
    ResultScoreCard(previewTieSpec.details as ResultDetails.Scores, rememberSceneClock(2.2f, frozen = true))
}
