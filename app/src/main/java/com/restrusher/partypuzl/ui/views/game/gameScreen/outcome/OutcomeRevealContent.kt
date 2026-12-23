package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.asPageInk
import com.restrusher.partypuzl.ui.views.game.gameScreen.AnimatedGameBackground
import com.restrusher.partypuzl.ui.views.game.gameScreen.BarEvent
import com.restrusher.partypuzl.ui.views.game.gameScreen.BarModeState
import com.restrusher.partypuzl.ui.views.game.gameScreen.CouplesEvent
import com.restrusher.partypuzl.ui.views.game.gameScreen.CouplesModeState
import com.restrusher.partypuzl.ui.views.game.gameScreen.GameScreenState
import com.restrusher.partypuzl.ui.views.game.gameScreen.OutcomeStage
import com.restrusher.partypuzl.ui.views.game.gameScreen.rememberGameBackground

/** The landed reward or punishment, popped in after [OutcomeSpinContent] finishes rolling. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
internal fun SharedTransitionScope.OutcomeRevealContent(
    uiState: GameScreenState,
    onTargetSelected: (String) -> Unit,
    onDone: () -> Unit,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    val theme = uiState.activeOutcomeTheme ?: return

    Box(modifier = modifier.fillMaxSize()) {
        OutcomeFlourish(theme = theme)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp)
        ) {
            OutcomeMedallion(theme = theme)
            Spacer(Modifier.height(20.dp))
            OutcomeKicker(theme = theme)
            Spacer(Modifier.height(20.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .outcomeTextBounds(this@OutcomeRevealContent, animatedVisibilityScope)
            ) {
                Text(
                    text = outcomeMessage(uiState.barMode.activeEvent, uiState.couplesMode.activeEvent),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(28.dp))
            OutcomeFooter(
                theme = theme,
                candidates = uiState.outcomeTargetCandidates,
                onTargetSelected = onTargetSelected,
                onDone = onDone
            )
        }
    }
}

@Composable
private fun OutcomeKicker(theme: OutcomeTheme, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            R.string.outcome_kicker,
            stringResource(theme.kickerRes),
            stringResource(theme.reveal.labelRes)
        ).uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 3.sp,
        color = theme.tone.asPageInk(),
        textAlign = TextAlign.Center,
        modifier = modifier
    )
}

private class OutcomePreviewStates : PreviewParameterProvider<GameScreenState> {
    override val values = sequenceOf(
        couples(CouplesEvent.GiveAKiss),
        couples(CouplesEvent.ActOfLove(requesterPlayerName = "Alice")),
        bar(BarEvent.GiveDrinksPickTarget(amount = 2, candidates = listOf("Alice", "Bruno"))),
        bar(BarEvent.TakeDrinks(amount = 3))
    )

    private fun couples(event: CouplesEvent) = GameScreenState(
        couplesMode = CouplesModeState(isActive = true, activeEvent = event),
        outcomeStage = OutcomeStage.REVEALED
    )

    private fun bar(event: BarEvent) = GameScreenState(
        barMode = BarModeState(isActive = true, activeEvent = event),
        outcomeStage = OutcomeStage.REVEALED
    )
}

@Preview(name = "OutcomeReveal – Light", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun OutcomeRevealContentPreview(
    @PreviewParameter(OutcomePreviewStates::class) uiState: GameScreenState
) {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { OutcomeRevealPreviewBody(uiState) }
}

@Preview(name = "OutcomeReveal – Dark", showBackground = true, widthDp = 360, heightDp = 640)
@Composable
private fun OutcomeRevealContentDarkPreview(
    @PreviewParameter(OutcomePreviewStates::class) uiState: GameScreenState
) {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { OutcomeRevealPreviewBody(uiState) }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun OutcomeRevealPreviewBody(uiState: GameScreenState) {
    Box(Modifier.fillMaxSize()) {
        AnimatedGameBackground(rememberGameBackground(uiState, gameModeNameRes = null))
        SharedTransitionLayout {
            AnimatedVisibility(visible = true) {
                OutcomeRevealContent(
                    uiState = uiState,
                    onTargetSelected = {},
                    onDone = {},
                    animatedVisibilityScope = this@AnimatedVisibility
                )
            }
        }
    }
}
