package com.restrusher.partypuzl.ui.views.game.gameScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.restrusher.partypuzl.R
import com.restrusher.partypuzl.data.models.Gender
import com.restrusher.partypuzl.data.models.InterestedIn
import com.restrusher.partypuzl.data.models.Player
import com.restrusher.partypuzl.data.preferences.ThemeMode
import com.restrusher.partypuzl.ui.theme.Ink
import com.restrusher.partypuzl.ui.theme.PartyPuzlTheme
import com.restrusher.partypuzl.ui.theme.appBackground
import com.restrusher.partypuzl.ui.theme.ink

@Composable
internal fun QuizChallengeContent(
    uiState: GameScreenState,
    onAnswerSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val question = uiState.quizQuestion ?: return
    val answered = uiState.selectedAnswerIndex != null

    Box(modifier = modifier) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Text(
                text = stringResource(R.string.quiz_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.ink(Ink.Standard),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = question.question,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            AnswerGrid(
                question = question,
                selectedIndex = uiState.selectedAnswerIndex,
                onAnswerSelected = { if (!answered) onAnswerSelected(it) }
            )
            if (answered) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(
                        if (uiState.isModeActive) R.string.tap_to_continue else R.string.tap_to_dismiss
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.ink(Ink.Tertiary),
                    textAlign = TextAlign.Center
                )
            }
        }
        uiState.selectedPlayer?.let { player ->
            Text(
                text = player.nickName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.ink(Ink.Strong),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }
    }
}

/** The options two to a row, each tile bubbling in after the one before it. */
@Composable
private fun AnswerGrid(
    question: QuizQuestion,
    selectedIndex: Int?,
    onAnswerSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        question.options.indices.chunked(2).forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                row.forEach { index ->
                    BubbleInTile(
                        order = index,
                        key = question,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        AnswerOptionButton(
                            text = question.options[index],
                            index = index,
                            selectedIndex = selectedIndex,
                            correctIndex = question.correctIndex,
                            onClick = { onAnswerSelected(index) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

private val previewPlayer = Player(1, "Carlos", Gender.Male, InterestedIn.Both)
private val previewQuestion = QuizQuestion(
    question = "What is the capital of France?",
    options = listOf("Berlin", "Paris", "Madrid", "Lisbon"),
    correctIndex = 1
)

@Preview(name = "Quiz – unanswered – Light", showBackground = true, widthDp = 360, heightDp = 500)
@Composable
private fun QuizUnansweredLightPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.LIGHT) {
        Box(Modifier.appBackground().fillMaxSize()) {
            QuizChallengeContent(
                uiState = GameScreenState(
                    selectedPlayer = previewPlayer,
                    quizQuestion = previewQuestion
                ),
                onAnswerSelected = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Preview(name = "Quiz – answered – Dark", showBackground = true, widthDp = 360, heightDp = 500)
@Composable
private fun QuizAnsweredDarkPreview() {
    PartyPuzlTheme(themeMode = ThemeMode.DARK) {
        Box(Modifier.appBackground().fillMaxSize()) {
            QuizChallengeContent(
                uiState = GameScreenState(
                    selectedPlayer = previewPlayer,
                    quizQuestion = previewQuestion,
                    selectedAnswerIndex = 0
                ),
                onAnswerSelected = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
