package com.anafthdev.game

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.game.component.MultipleChoicePad
import com.anafthdev.game.component.TrueOrFalsePad
import com.anafthdev.game.data.GamePad
import com.anafthdev.game.data.LocalQuestionDataProvider
import com.anafthdev.game.session.GameSessionState
import com.anafthdev.ui.mb_component.MbIconButton
import com.anafthdev.ui.mb_component.MbMathView
import com.anafthdev.ui.mb_component.MbProgressBar
import com.anafthdev.ui.mb_component.MbTopAppBar
import com.anafthdev.ui.mb_component.rememberMbMathState
import com.anafthdev.ui.theme.MathBrainiacTheme
import com.anafthdev.ui.theme.MbTheme
import timber.log.Timber

@Preview(showSystemUi = true)
@Composable
private fun GameScreenPreview() {
	var state by remember { mutableStateOf(GameState()) }

	MathBrainiacTheme {
		GameScreenContent(
			state = state,
			gameSessionState = GameSessionState(
				timeLeft = 16,
				maxTime = 30,
				questions = LocalQuestionDataProvider.TrueOrFalse.values,
				currentQuestionIndex = 2
			),
			onNavigationIconClicked = {},
			onAnswerClicked = {},
			onStartTimer = {}
		)
	}
}

@Composable
fun GameScreen(
	viewModel: GameViewModel,
	modifier: Modifier = Modifier,
	onNavigationIconClicked: () -> Unit
) {

	val state by viewModel.state.collectAsStateWithLifecycle()
	val gameSessionState by viewModel.gameSessionState.collectAsStateWithLifecycle()

	LaunchedEffect(Unit) {
		viewModel.startSession()
	}

	GameScreenContent(
		state = state,
		gameSessionState = gameSessionState,
		onNavigationIconClicked = onNavigationIconClicked,
		onAnswerClicked = viewModel::checkAnswer,
		onStartTimer = {
			viewModel.startTimer()
		},
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.fillMaxSize()
	)
}

/**
 * @param state The current state of the game
 * @param gameSessionState The current state of the game session
 * @param onNavigationIconClicked A function that is called when the navigation icon is clicked.
 * @param onStartTimer A function that is called when the timer should be started.
 */
@Composable
private fun GameScreenContent(
	state: GameState,
	gameSessionState: GameSessionState,
	modifier: Modifier = Modifier,
	onAnswerClicked: (String) -> Unit,
	onNavigationIconClicked: () -> Unit,
	onStartTimer: () -> Unit
) {

	var questionRendered by remember { mutableStateOf(false) }
	var answerRendered by remember { mutableStateOf(false) }

	LaunchedEffect(questionRendered, answerRendered) {
		if (questionRendered && answerRendered) onStartTimer()

		Timber.d("questionRendered: $questionRendered, answerRendered: $answerRendered")
	}

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		MbTopAppBar(
			title = {
				Text(
					text = stringResource(state.gameCategory.localizedName),
					style = MaterialTheme.typography.titleLarge,
					fontWeight = FontWeight.SemiBold
				)
			},
			navigationIcon = {
				MbIconButton(onClick = onNavigationIconClicked) {
					Icon(
						imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
						contentDescription = null
					)
				}
			},
			actions = {
				Text(
					text = "${gameSessionState.currentQuestionIndex + 1}/${gameSessionState.questions.size}",
					style = MaterialTheme.typography.bodyMedium
				)

				Spacer(modifier = Modifier.width(8.dp))
			}
		)

		GameProgressBar(
			progress = {
				(gameSessionState.timeLeft.toFloat() / gameSessionState.maxTime).let {
					if (it.isNaN()) 0f else it
				}
			},
			timeLeft = { gameSessionState.timeLeft },
			modifier = Modifier
				.fillMaxWidth(0.92f)
		)

		QuestionBar(
			modifier = Modifier
				.fillMaxWidth(0.92f)
				.heightIn(max = 128.dp)
		) {
			MathView(
				formula = gameSessionState.currentQuestion?.question ?: "",
				onRenderComplete = {
					questionRendered = true
				},
				modifier = Modifier
					.fillMaxSize()
			)
		}

		Spacer(modifier = Modifier.weight(1f))

		when (state.gamePad) {
			GamePad.MultipleChoice -> MultipleChoicePad(
				answers = gameSessionState.currentQuestion?.answers ?: emptyList(),
				onAnswerClicked = onAnswerClicked,
				onAllPadRendered = {
					answerRendered = true
				},
				modifier = Modifier
					.fillMaxWidth(0.92f)
			)
			GamePad.TrueOrFalse -> TrueOrFalsePad(
				onFalseClicked = {

				},
				onTrueClicked = {

				},
				modifier = Modifier
					.fillMaxWidth(0.92f)
			)
			GamePad.Num -> {}
		}

		Spacer(modifier = Modifier.height(24.dp))
	}
}

/**
 * @param progress A function that returns the progress of the progress bar as a float between 0 and 1.
 * @param timeLeft A function that returns the time left in the current game session [GameSessionState.timeLeft].
 */
@Composable
private fun GameProgressBar(
	progress: () -> Float,
	timeLeft: () -> Int,
	modifier: Modifier = Modifier
) {
	MbProgressBar(
		progress = progress,
		modifier = modifier
	) {
		Text(
			text = buildString {
				val mTimeLeft = timeLeft()

				append(mTimeLeft)
				append(" ${stringResource(id = if (mTimeLeft > 1) R.string.seconds else R.string.second)}")
			}
		)
	}
}

@Composable
private fun QuestionBar(
	modifier: Modifier = Modifier,
	content: @Composable BoxScope.() -> Unit
) {

	Box(
		contentAlignment = Alignment.Center,
		content = content,
		modifier = modifier
			.heightIn(72.dp)
			.clip(RoundedCornerShape(16.dp))
			.background(MbTheme.colorScheme.primaryContainer)
			.padding(16.dp)
	)
}

@Composable
private fun MathView(
	formula: String,
	modifier: Modifier = Modifier,
	onRenderComplete: () -> Unit
) {
	val mathState = rememberMbMathState(
		onRenderComplete = { onRenderComplete() }
	)

	LaunchedEffect(formula) {
		mathState.updateFormula(formula)
	}

	MbMathView(
		state = mathState,
		modifier = modifier
	)
}
