package com.restrusher.partypuzl.ui.views.game.miniGames.hotPotato

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.ui.theme.BrandTeal
import com.restrusher.partypuzl.ui.theme.BurnHalo
import com.restrusher.partypuzl.ui.theme.HotPotatoBoomTone
import com.restrusher.partypuzl.ui.theme.playerTint
import com.restrusher.partypuzl.ui.views.game.miniGames.common.AccentPillButton
import com.restrusher.partypuzl.ui.views.game.miniGames.common.FitToHeight
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.riseIn
import com.restrusher.partypuzl.ui.views.game.miniGames.results.BackdropColors
import com.restrusher.partypuzl.ui.views.game.miniGames.results.HeadlineColors
import com.restrusher.partypuzl.ui.views.game.miniGames.results.NameBadgeColors
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultBackdrop
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultBadge
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultHeadline
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultNameBadge
import com.restrusher.partypuzl.ui.views.game.miniGames.results.ResultPlayer
import com.restrusher.partypuzl.ui.views.game.miniGames.results.SafePlayers
import com.restrusher.partypuzl.ui.views.game.miniGames.results.StatPill

private const val CONTINUE_AT = 1.4f
private val BoomDesignHeight = 760.dp

/** How the game ended: who was holding it, who got away, and the round's two numbers. */
@Immutable
internal data class BoomSummary(val loser: Player, val safe: List<ResultPlayer>, val passes: Int, val seconds: Float)

/** What the BOOM screen shows, or null before there are any players. */
internal fun HotPotatoState.boomSummary(): BoomSummary? = holder?.let { loser ->
    val survivors = safe.map { ResultPlayer(it, playerTint(players.indexOf(it))) }
    BoomSummary(loser, survivors, hold.passes, elapsedMs / 1000f)
}

internal val previewBoom = checkNotNull(previewPotatoState.boomSummary())

/**
 * Hot Potato's own results screen, built from the shared results' pieces. [clock] starts at the
 * flash. Continue only works once it is on screen, so a late double-tap can't skip the result.
 */
@Composable
internal fun HotPotatoBoomScreen(
    boom: BoomSummary,
    clock: SceneClock,
    seconds: () -> Float,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tone = HotPotatoBoomTone
    val glow = tone.glow ?: tone.word
    Box(modifier = modifier.fillMaxSize()) {
        ResultBackdrop(BackdropColors(tone.background, glow, tone.floor ?: glow, emptyList()), animate = false)
        EmberDrift(heat = 0.55f, seconds = seconds)
        FitToHeight(BoomDesignHeight, Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Column(Modifier.fillMaxSize()) {
                ResultHeadline(stringResource(R.string.hot_potato_boom), HeadlineColors(tone.word, glow), clock, showRings = false)
                SootyHolder(boom.loser, clock, seconds)
                Spacer(Modifier.weight(0.4f))
                ResultNameBadge(
                    title = boom.loser.nickName,
                    badge = ResultBadge(R.string.hot_potato_lose_badge, R.drawable.ic_deal_dare_flame),
                    colors = NameBadgeColors(BurnHalo, tone.badge),
                    clock = clock
                )
                Spacer(Modifier.height(18.dp).weight(0.3f, fill = false))
                BoomStats(boom, clock)
                Spacer(Modifier.weight(1f))
                AccentPillButton(
                    text = stringResource(R.string.mini_game_result_continue),
                    color = BrandTeal,
                    onClick = { if (clock.seconds >= CONTINUE_AT) onContinue() },
                    trailingIconRes = R.drawable.ic_keyboard_arrow_right,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 22.dp).riseIn(clock, CONTINUE_AT)
                )
            }
        }
    }
}

@Composable
private fun BoomStats(boom: BoomSummary, clock: SceneClock, modifier: Modifier = Modifier) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.riseIn(clock, 1.1f)) {
            StatPill(stringResource(R.string.hot_potato_passes).uppercase(), boom.passes.toString(), valueFirst = true)
            StatPill(
                label = stringResource(R.string.hot_potato_seconds).uppercase(),
                value = stringResource(R.string.hot_potato_seconds_value, boom.seconds),
                valueFirst = true
            )
        }
        SafePlayers(boom.safe, HotPotatoBoomTone.background, Modifier.riseIn(clock, 1.25f))
    }
}

@Preview(name = "HotPotatoBoomScreen", showBackground = true, widthDp = 396, heightDp = 860)
@Composable
private fun HotPotatoBoomScreenPreview() {
    HotPotatoBoomScreen(previewBoom, rememberSceneClock(3f, frozen = true), { 0.3f }, {})
}

@Preview(name = "HotPotatoBoomScreen – Dark, short phone", showBackground = true, widthDp = 360, heightDp = 640, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HotPotatoBoomScreenDarkPreview() {
    HotPotatoBoomScreen(previewBoom, rememberSceneClock(3f, frozen = true), { 0.3f }, {})
}
