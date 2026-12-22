package com.restrusher.partypuzl.ui.views.game.miniGames.results

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneBeat
import com.restrusher.partypuzl.ui.views.game.miniGames.common.SceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.common.dropIn
import com.restrusher.partypuzl.ui.views.game.miniGames.common.popIn
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberAmbientSeconds
import com.restrusher.partypuzl.ui.views.game.miniGames.common.rememberSceneClock
import com.restrusher.partypuzl.ui.views.game.miniGames.intro.MiniGameArt

/** Height of the band the heroes, their crown or cloud, and a winner's prop take up. */
internal val HeroesHeight = 240.dp

private val PropOrigin = TransformOrigin(0.5f, 0.9f)
private val PropSize = 92.dp

/** The avatar sits this far left of centre to make room for the prop. */
private val PropBalance = 27.dp

/**
 * The player (or players) the result is about, with what they earned: a crown and the
 * game's picture for a winner, a rain cloud for a loser.
 */
@Composable
internal fun ResultHeroes(spec: MiniGameResultSpec, clock: SceneClock, modifier: Modifier = Modifier, animate: Boolean = true) {
    Box(contentAlignment = Alignment.TopCenter, modifier = modifier.fillMaxWidth().height(HeroesHeight)) {
        if (spec.heroes.size == 1) {
            SoloHero(spec.heroes.first(), spec, clock, animate)
        } else {
            GroupHeroes(spec, clock, animate)
        }
    }
}

@Composable
private fun SoloHero(hero: ResultPlayer, spec: MiniGameResultSpec, clock: SceneClock, animate: Boolean) {
    val won = spec.kind == ResultKind.WIN
    val seconds by rememberAmbientSeconds(animate && won)
    Box(modifier = Modifier.offset(x = if (spec.prop == null) PropBalance else 0.dp).size(230.dp, HeroesHeight)) {
        ResultAvatar(
            hero = hero,
            look = if (won) AvatarLook.CHAMPION else AvatarLook.LOSER,
            size = 156.dp,
            animate = animate,
            modifier = Modifier.offset(10.dp, 54.dp).dropIn(clock, SceneBeat(0.45f, 0.7f))
        )
        if (won) {
            ResultCrown(Modifier.offset(16.dp, 0.dp).crownLanding(clock))
        } else {
            RainCloud(Modifier.offset(32.dp, 10.dp).popIn(clock, SceneBeat(1.0f, 0.4f)), animate)
        }
        spec.prop?.let {
            MiniGameArt(it, Modifier.offset(126.dp, 140.dp).popIn(clock, SceneBeat(1.05f, 0.4f), PropOrigin).wobble { seconds }, PropSize)
        }
    }
}

@Composable
private fun GroupHeroes(spec: MiniGameResultSpec, clock: SceneClock, animate: Boolean) {
    val count = spec.heroes.size
    val avatar = groupAvatarSize(count)
    val lost = spec.kind == ResultKind.LOSE
    Row(
        horizontalArrangement = Arrangement.spacedBy(if (count == 2) 40.dp else 14.dp),
        modifier = Modifier.offset(y = 136.dp - avatar / 2)
    ) {
        spec.heroes.forEachIndexed { index, hero ->
            ResultAvatar(
                hero = hero,
                look = if (lost) AvatarLook.LOSER else AvatarLook.EVEN,
                size = avatar,
                animate = animate,
                modifier = Modifier.slideInFromSide(clock, fromLeft = index < count / 2f)
            )
        }
    }
}

/** Two players get big avatars; more share the width (the design's `min(104, 340 / n − 8)`). */
private fun groupAvatarSize(count: Int): Dp = if (count == 2) 136.dp else minOf(104f, 340f / count - 8f).dp

@Preview(name = "ResultHeroes", showBackground = true, backgroundColor = 0xFF0D1A2B, widthDp = 400)
@Composable
private fun ResultHeroesPreview() {
    ResultHeroes(previewWinSpec, rememberSceneClock(2.2f, frozen = true), animate = false)
}

@Preview(name = "ResultHeroes – Dark", showBackground = true, backgroundColor = 0xFF0B1020, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ResultHeroesDarkPreview() {
    ResultHeroes(previewSharedLoseSpec, rememberSceneClock(2.2f, frozen = true), animate = false)
}
