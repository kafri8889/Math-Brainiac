package com.anafthdev.mathbrainiac.feature.game.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.data.GamePad
import com.anafthdev.mathbrainiac.data.LocalQuestionDataProvider
import com.anafthdev.mathbrainiac.feature.game.GameSessionEvent
import com.anafthdev.mathbrainiac.feature.game.GameSessionState
import com.anafthdev.mathbrainiac.feature.game.GameSessionViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.VibratorManager
import com.anafthdev.mathbrainiac.foundation.extension.asSp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MathView
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton3D
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbIconButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbProgressBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePad
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePadDefaults
import com.anafthdev.mathbrainiac.foundation.uicomponent.TrueOrFalsePad
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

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
			onAnswerClicked = {}
		)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
	viewModel: GameViewModel,
	gameSessionViewModel: GameSessionViewModel,
	modifier: Modifier = Modifier,
	onNavigationIconClicked: () -> Unit,
	onGameFinished: (isNewHighScore: Boolean, isGameValid: Boolean) -> Unit
) {
	val context = LocalContext.current

	val state by viewModel.state.collectAsStateWithLifecycle()
	val gameSessionState by gameSessionViewModel.state.collectAsStateWithLifecycle()

	val scope = rememberCoroutineScope()
	val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	val vibrationManager = remember(context) {
		VibratorManager(context)
	}

	/**
	 * When user press back button or navigation icon, show end game confirmation dialog
	 */
	var isEndGameConfirmationBottomSheetVisible by rememberSaveable { mutableStateOf(false) }
	var hasNavigate by remember { mutableStateOf(false) }

	BackHandler {
		isEndGameConfirmationBottomSheetVisible = true
	}

	if (isEndGameConfirmationBottomSheetVisible) {
		ModalBottomSheet(
			sheetState = bottomSheetState,
			shape = RoundedCornerShape(0),
			onDismissRequest = {
				isEndGameConfirmationBottomSheetVisible = false
			}
		) {
			EndGameConfirmationBottomSheet(
				onQuitClicked = {
					scope
						.launch { bottomSheetState.hide() }
						.invokeOnCompletion {
							if (!bottomSheetState.isVisible) {
								isEndGameConfirmationBottomSheetVisible = false
								onNavigationIconClicked()
							}
						}
				},
				onCancelClicked = {
					scope
						.launch { bottomSheetState.hide() }
						.invokeOnCompletion {
							if (!bottomSheetState.isVisible) {
								isEndGameConfirmationBottomSheetVisible = false
							}
						}
				},
				modifier = Modifier
					.fillMaxWidth()
					.padding(16.dp)
			)
		}
	}

	SideEffect {
		if (gameSessionViewModel.isSessionRunning) {
			viewModel.startCountDownTimer(gameSessionViewModel::startTimer)
		}
	}

	LaunchedEffect(Unit) {
		gameSessionViewModel.event.collect { event ->
			if (event is GameSessionEvent.GameFinished && !hasNavigate) {
				if (gameSessionState.isEndlessMode) {
					if (state.vibrationEnabled) vibrationManager.vibrate(500)
					delay(2.seconds)
				}

				onGameFinished(event.isNewHighScore, event.isValid)
				hasNavigate = true
			}
		}
	}

	LaunchedEffect(gameSessionState.gameCategory) {
		viewModel.setGamePad(
			when (gameSessionState.gameCategory) {
				GameCategory.TrueOrFalse -> GamePad.TrueOrFalse
				else -> GamePad.MultipleChoice
			}
		)
	}

	GameScreenContent(
		state = state,
		gameSessionState = gameSessionState,
		onNavigationIconClicked = {
			isEndGameConfirmationBottomSheetVisible = true
		},
		onAnswerClicked = gameSessionViewModel::recordAnswer,
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.fillMaxSize()
	)
}

/**
 * @param state The current state of the game
 * @param gameSessionState The current state of the game session
 * @param onNavigationIconClicked A function that is called when the navigation icon is clicked.
 */
@Composable
private fun GameScreenContent(
	state: GameState,
	gameSessionState: GameSessionState,
	modifier: Modifier = Modifier,
	onAnswerClicked: (String) -> Unit,
	onNavigationIconClicked: () -> Unit
) {

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		MbTopAppBar(
			title = {
				Text(
					text = stringResource(gameSessionState.gameCategory.localizedName),
					style = MaterialTheme.typography.titleMedium,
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
					style = MaterialTheme.typography.bodyMedium,
					text = if (gameSessionState.isEndlessMode) "${gameSessionState.currentQuestionIndex + 1}"
					else "${gameSessionState.currentQuestionIndex + 1}/${gameSessionState.questions.size}"
				)

				Spacer(modifier = Modifier.width(8.dp))
			}
		)

		Box(
			modifier = Modifier
				.weight(1f)
		) {
			GameScreenInnerContent(
				timeLeft = gameSessionState.timeLeft,
				maxTime = gameSessionState.maxTime,
				gamePad = state.gamePad,
				gameCategory = gameSessionState.gameCategory,
				currentQuestion = gameSessionState.currentQuestion,
				isEndlessMode = gameSessionState.isEndlessMode,
				onAnswerClicked = onAnswerClicked,
				modifier = Modifier
					.fillMaxSize()
			)

			androidx.compose.animation.AnimatedVisibility(
				visible = state.gameCountDownTimer > 0,
				enter = fadeIn(tween(0), 1f), // No animation
				exit = fadeOut(tween(256))
			) {
				CountDownText(
					timeLeft = state.gameCountDownTimer,
					modifier = Modifier
						.fillMaxSize()
				)
			}
		}
	}
}

/**
 * Game screen content without top app bar
 */
@Composable
private fun GameScreenInnerContent(
	timeLeft: Int,
	maxTime: Int,
	gamePad: GamePad,
	gameCategory: GameCategory,
	currentQuestion: Question?,
	isEndlessMode: Boolean,
	modifier: Modifier = Modifier,
	onAnswerClicked: (String) -> Unit
) {
	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		GameProgressBar(
			progress = {
				(timeLeft.toFloat() / maxTime).let {
					if (it.isNaN()) 0f else it
				}
			},
			timeLeft = { timeLeft },
			modifier = Modifier
				.fillMaxWidth(0.92f)
		)

		QuestionBar(
			modifier = Modifier
				.fillMaxWidth(0.92f)
				.height(192.dp)
		) {
			MathView(
				formula = currentQuestion?.question ?: "",
				displayMode = true,
				modifier = Modifier
					.fillMaxSize()
			)
		}

		Spacer(modifier = Modifier.weight(1f))

		// TODO: Di endless mode, kalo user ga ngejawab sampe waktu habis, padnya ga ngehighlight, fix!
		when (gamePad) {
			GamePad.MultipleChoice -> MultipleChoicePad(
				answers = currentQuestion?.answers?.toImmutableList() ?: persistentListOf(),
				onAnswerClicked = onAnswerClicked,
				correctAnswer = if (isEndlessMode) currentQuestion?.correctAnswer ?: "" else null,
				padHeight = if (gameCategory == GameCategory.Matrix) 96.dp
				else MultipleChoicePadDefaults.ANSWER_PAD_MIN_HEIGHT,
				modifier = Modifier
					.fillMaxWidth(0.92f)
			)
			GamePad.TrueOrFalse -> TrueOrFalsePad(
				onFalseClicked = {
					onAnswerClicked(false.toString())
				},
				onTrueClicked = {
					onAnswerClicked(true.toString())
				},
				modifier = Modifier
					.fillMaxWidth(0.92f)
					.padding(bottom = 24.dp)
			)
			GamePad.Num -> {}
		}

		Spacer(modifier = Modifier.height(16.dp))
	}
}

@Composable
private fun EndGameConfirmationBottomSheet(
	modifier: Modifier = Modifier,
	onCancelClicked: () -> Unit,
	onQuitClicked: () -> Unit
) {

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		Text(
			text = stringResource(id = R.string.quit_game),
			style = MaterialTheme.typography.titleMedium,
			fontWeight = FontWeight.SemiBold
		)
		
		Text(
			text = stringResource(id = R.string.quit_game_msg),
			style = MaterialTheme.typography.bodyMedium,
			textAlign = TextAlign.Center
		)
		
		MbButton3D(
			onClick = onCancelClicked,
			modifier = Modifier
				.height(ButtonDefaults.MinHeight)
		) {
			Box(
				contentAlignment = Alignment.Center,
				modifier = Modifier
					.fillMaxSize()
			) {
				Text(
					text = stringResource(id = R.string.keep_going).uppercase(),
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.SemiBold
				)
			}
		}

		TextButton(
			onClick = onQuitClicked,
			modifier = Modifier
				.fillMaxWidth()
		) {
			Text(
				text = stringResource(id = R.string.quit).uppercase(),
				color = MbTheme.colorScheme.red,
				style = MaterialTheme.typography.titleMedium,
				fontWeight = FontWeight.SemiBold
			)
		}
	}
}

@Composable
private fun CountDownText(
	timeLeft: Int,
	modifier: Modifier = Modifier
) {
	Box(
		contentAlignment = Alignment.Center,
		modifier = Modifier
			.background(MaterialTheme.colorScheme.background)
			.then(modifier)
	) {
		AnimatedContent(
			label = "count_down_timer",
			targetState = timeLeft.toString(),
			transitionSpec = {
				scaleIn(
					animationSpec = tween(256)
				) togetherWith  scaleOut(
					animationSpec = tween(256)
				)
			}
		) { time ->
			Text(
				text = time,
				color = MbTheme.colorScheme.primary,
				fontWeight = FontWeight.Bold,
				style = MaterialTheme.typography.displayLarge.copy(
					fontSize = 64.asSp(true)
				)
			)
		}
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
			textAlign = TextAlign.Center,
			style = LocalTextStyle.current.copy(
				fontSize = LocalTextStyle.current.fontSize.asSp(true),
				lineHeightStyle = LineHeightStyle(
					alignment = LineHeightStyle.Alignment.Center,
					trim = LineHeightStyle.Trim.Both
				)
			),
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
			.heightIn(128.dp)
			.clip(RoundedCornerShape(16.dp))
			.background(MbTheme.colorScheme.primaryContainer)
			.padding(16.dp)
	)
}
