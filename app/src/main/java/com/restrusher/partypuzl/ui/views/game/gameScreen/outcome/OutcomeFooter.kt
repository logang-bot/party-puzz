package com.restrusher.partypuzl.ui.views.game.gameScreen.outcome

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.views.game.gameScreen.DealOptionButton
import com.restrusher.partypuzl.ui.views.game.gameScreen.EventCategory

/**
 * One button per [candidates] entry while a bar reward still needs a target, then Done. The two
 * swap inside an `AnimatedContent` so the outcome above glides to its new height instead of jumping.
 */
@Composable
internal fun OutcomeFooter(
    theme: OutcomeTheme,
    candidates: List<String>?,
    onTargetSelected: (String) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = candidates,
        transitionSpec = { fadeIn(tween(250, delayMillis = 150)) togetherWith fadeOut(tween(150)) },
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxWidth(),
        label = "outcomeFooter"
    ) { names ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (names == null) {
                OutcomeDoneButton(theme = theme, onClick = onDone)
            } else {
                names.forEach { name ->
                    DealOptionButton(
                        text = name,
                        onClick = { onTargetSelected(name) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun OutcomeDoneButton(
    theme: OutcomeTheme,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(CircleShape)
            .background(Brush.linearGradient(theme.gradient))
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 28.dp, vertical = 12.dp)
    ) {
        Text(
            text = stringResource(R.string.outcome_done).uppercase(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.1.em,
            color = theme.reveal.onGradient
        )
        Icon(
            painter = painterResource(R.drawable.ic_keyboard_arrow_right),
            contentDescription = null,
            tint = theme.reveal.onGradient,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Preview(name = "OutcomeFooter – Light", showBackground = true, widthDp = 360, heightDp = 260)
@Composable
private fun OutcomeFooterPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) { OutcomeFooterPreviewBody() }
}

@Preview(name = "OutcomeFooter – Dark", showBackground = true, widthDp = 360, heightDp = 260)
@Composable
private fun OutcomeFooterDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) { OutcomeFooterPreviewBody() }
}

@Composable
private fun OutcomeFooterPreviewBody() {
    val theme = outcomeTheme(OutcomeMode.BAR, EventCategory.REWARD)
    Column(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.appBackground().padding(20.dp)
    ) {
        OutcomeFooter(theme, candidates = listOf("Alice", "Bruno"), onTargetSelected = {}, onDone = {})
        OutcomeFooter(theme, candidates = null, onTargetSelected = {}, onDone = {})
    }
}
