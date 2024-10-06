package com.anafthdev.mathbrainiac.feature.game.game

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.data.GamePad
import com.anafthdev.mathbrainiac.feature.game.GameSessionEvent
import com.anafthdev.mathbrainiac.feature.game.GameSessionState
import com.anafthdev.mathbrainiac.feature.game.GameSessionViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.VibratorManager
import com.anafthdev.mathbrainiac.foundation.extension.asSp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton3D
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbIconButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbMathView
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbProgressBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePad
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePadDefaults
import com.anafthdev.mathbrainiac.foundation.uicomponent.TrueOrFalsePad
import com.anafthdev.mathbrainiac.foundation.uicomponent.rememberMbMathState
import com.anafthdev.mathbrainiac.model.Question
import com.anafthdev.mathbrainiac.model.Session
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import timber.log.Timber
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
				currentQuestionIndex = 2
			),
			onNavigationIconClicked = {},
			onAnswerClicked = {},
			session = null,
			questions = persistentListOf()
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

	val session by gameSessionViewModel.currentSession.collectAsStateWithLifecycle()
	val questions by gameSessionViewModel.questions.collectAsStateWithLifecycle()

	val scope = rememberCoroutineScope()
	val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
	val vibrationManager = remember(context) {
		VibratorManager(context)
	}

	/**
	 * When user press back button or navigation icon, show end game confirmation dialog
	 */
	var isEndGameConfirmationBottomSheetVisible by rememberSaveable { mutableStateOf(false) }
	var isUseExtraLifeConfirmationDialogVisible by rememberSaveable { mutableStateOf(false) }
	var hasUseExtraLife by rememberSaveable { mutableStateOf(false) }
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
								gameSessionViewModel.stopSession(true)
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

	if (isUseExtraLifeConfirmationDialogVisible) {
		UseExtraLifeConfirmationDialog(
			ownedExtraLife = state.powerUpPreference.ownedExtraLife,
			onConfirmClicked = {
				isUseExtraLifeConfirmationDialogVisible = false
				hasUseExtraLife = true

				viewModel.useExtraLife()
				viewModel.enableAnswerPad()
				gameSessionViewModel.endSessionOrContinue(continueSession = true)
			},
			onDenyClicked = {
				gameSessionViewModel.endSessionOrContinue(continueSession = false)
			}
		)
	}

	SideEffect {
		// If session running and game countdown timer greater than 0, start count down timer and start game.
		// Otherwise if game countdown timer less than 0, indicate the game has started.
		if (gameSessionViewModel.isSessionRunning && state.gameCountDownTimer > 0) {
			viewModel.startCountDownTimer(gameSessionViewModel::startTimer)
		}
	}

	LaunchedEffect(Unit) {
		gameSessionViewModel.event.collect { event ->
			if (event is GameSessionEvent.GameFinished) {
				viewModel.disableAnswerPad()

				if (session?.isEndlessMode == true) {
					if (state.vibrationEnabled) vibrationManager.vibrate(500)
					if (!hasUseExtraLife && state.powerUpPreference.ownedExtraLife > 0) {
						isUseExtraLifeConfirmationDialogVisible = true
					} else gameSessionViewModel.endSessionOrContinue(continueSession = false)

					delay(2.seconds)
				} else gameSessionViewModel.endSessionOrContinue(continueSession = false)
			}

			if (event is GameSessionEvent.SessionEnded && !hasNavigate) {
				onGameFinished(event.isNewHighScore, event.isValid)
				hasNavigate = true
			}
		}
	}

	LaunchedEffect(session?.gameCategory) {
		viewModel.setGamePad(
			when (session?.gameCategory) {
				GameCategory.TrueOrFalse -> GamePad.TrueOrFalse
				else -> GamePad.MultipleChoice
			}
		)
	}

	GameScreenContent(
		state = state,
		session = session,
		questions = questions,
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
	session: Session?,
	questions: ImmutableList<Question>,
	gameSessionState: GameSessionState,
	modifier: Modifier = Modifier,
	onAnswerClicked: (String) -> Unit,
	onNavigationIconClicked: () -> Unit
) {

	var currentQuestion by rememberSaveable {
		mutableStateOf<Question?>(null)
	}

	LaunchedEffect(questions, gameSessionState.currentQuestionIndex) {
		currentQuestion = questions.getOrNull(gameSessionState.currentQuestionIndex)
	}

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		MbTopAppBar(
			title = {
				Text(
					text = if (session != null) stringResource(session.gameCategory.localizedName) else "",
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
					text = if (session?.isEndlessMode == true) "${gameSessionState.currentQuestionIndex + 1}"
					else "${gameSessionState.currentQuestionIndex + 1}/${questions.size}"
				)

				Spacer(modifier = Modifier.width(8.dp))
			}
		)

		Box(
			modifier = Modifier
				.weight(1f)
		) {
			if (currentQuestion != null) {
				GameScreenInnerContent(
					isGameStarted = state.gameCountDownTimer <= 0,
					timeLeft = gameSessionState.timeLeft,
					maxTime = session?.maxTime ?: 0,
					currentQuestionIndex = gameSessionState.currentQuestionIndex,
					gamePad = state.gamePad,
					canAnswer = state.canAnswer,
					gameCategory = session?.gameCategory ?: GameCategory.FractionSimplification,
					currentQuestion = currentQuestion,
					isEndlessMode = session?.isEndlessMode == true,
					onAnswerClicked = onAnswerClicked,
					modifier = Modifier
						.fillMaxSize()
				)
			}

			androidx.compose.animation.AnimatedVisibility(
				visible = state.gameCountDownTimer > 0 && currentQuestion != null,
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
 *
 * @param isGameStarted Whether the game has started or not, true if [GameState.gameCountDownTimer] <= 0
 */
@Composable
private fun GameScreenInnerContent(
	isGameStarted: Boolean,
	timeLeft: Int,
	maxTime: Int,
	currentQuestionIndex: Int,
	gamePad: GamePad,
	canAnswer: Boolean,
	gameCategory: GameCategory,
	currentQuestion: Question?,
	isEndlessMode: Boolean,
	modifier: Modifier = Modifier,
	onAnswerClicked: (String) -> Unit
) {
	var isKaTeXLoaded by remember { mutableStateOf(false) }
	var isCorrect by rememberSaveable { mutableStateOf<Boolean?>(null) }

	val mathState = rememberMbMathState(
		initialFormula = currentQuestion?.question ?: "Question not ready :(",
		initialDisplayMode = true,
		onKaTeXLoaded = { isKaTeXLoaded = true }
	)

	LaunchedEffect(currentQuestion, isKaTeXLoaded) {
		Timber.d("Current question: $currentQuestion, is math view ready? $isKaTeXLoaded")
		if (isKaTeXLoaded && currentQuestion != null && currentQuestion.question.isNotBlank()) {
			mathState.updateFormula(currentQuestion.question)
			isCorrect = null
		}
	}

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		GameProgressBar(
			maxTime = maxTime,
			currentQuestionIndex = currentQuestionIndex,
			timeLeft = { timeLeft },
			modifier = Modifier
				.fillMaxWidth(0.92f)
		)

		QuestionBar(
			modifier = Modifier
				.fillMaxWidth(0.92f)
				.height(192.dp)
		) {
			Box(
				modifier = Modifier
					.padding(8.dp)
			) {
				MbMathView(
					state = mathState,
					containerColor = MbTheme.colorScheme.primaryContainer,
					modifier = modifier
						.fillMaxSize()
				)
			}
		}

		Spacer(modifier = Modifier.weight(1f))

		when (gamePad) {
			GamePad.MultipleChoice -> MultipleChoicePad(
				answers = currentQuestion?.answers?.toImmutableList() ?: persistentListOf(),
				enableClick = canAnswer && isGameStarted,
				enableHighlight = isEndlessMode,
				onAnswerClicked = onAnswerClicked,
				correctAnswer = if (isEndlessMode) currentQuestion?.correctAnswer ?: "" else null,
				padHeight = if (gameCategory == GameCategory.Matrix) 96.dp
				else MultipleChoicePadDefaults.ANSWER_PAD_MIN_HEIGHT,
				modifier = Modifier
					.fillMaxWidth(0.92f)
			)
			GamePad.TrueOrFalse -> TrueOrFalsePad(
				isCorrect = isCorrect,
				enableClick = canAnswer && isGameStarted,
				correctAnswer = if (isEndlessMode) currentQuestion?.correctAnswer?.toBooleanStrictOrNull() else null,
				onFalseClicked = {
					if (false != currentQuestion?.correctAnswer?.toBooleanStrictOrNull()) isCorrect = false
					onAnswerClicked(false.toString())
				},
				onTrueClicked = {
					if (true != currentQuestion?.correctAnswer?.toBooleanStrictOrNull()) isCorrect = false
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
fun UseExtraLifeConfirmationDialog(
	ownedExtraLife: Int,
	modifier: Modifier = Modifier,
	onConfirmClicked: () -> Unit,
	onDenyClicked: () -> Unit
) {
	AlertDialog(
		onDismissRequest = onDenyClicked,
		modifier = modifier,
		properties = DialogProperties(
			dismissOnBackPress = false,
			dismissOnClickOutside = false
		),
		title = {
			Text(stringResource(R.string.use_extra_life_confirmation_title))
		},
		text = {
			Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
				Text(stringResource(R.string.use_extra_life_confirmation_text))

				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(8.dp)
				) {
					Image(
						painter = painterResource(R.drawable.ic_extra_life),
						contentDescription = null,
						modifier = Modifier
							.size(24.dp)
					)

					Text(ownedExtraLife.toString())
				}
			}
		},
		icon = {
			Image(
				painter = painterResource(R.drawable.ic_extra_life),
				contentDescription = null,
				modifier = Modifier
					.size(48.dp)
			)
		},
		confirmButton = {
			MbButton(
				onClick = onConfirmClicked
			) {
				Text(stringResource(R.string.yes))
			}
		},
		dismissButton = {
			TextButton(
				onClick = onDenyClicked
			) {
				Text(stringResource(R.string.no))
			}
		}
	)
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
 * @param timeLeft A function that returns the time left in the current game session [GameSessionState.timeLeft].
 */
@Composable
private fun GameProgressBar(
	timeLeft: () -> Int,
	currentQuestionIndex: Int,
	maxTime: Int,
	modifier: Modifier = Modifier
) {

	val progress = remember { Animatable(1f, 0.001f) }

	LaunchedEffect(currentQuestionIndex) {
		progress.snapTo(1f)
		progress.animateTo(
			targetValue = 0f,
			animationSpec = tween(
				durationMillis = (maxTime + 1) * 1000,
				delayMillis = if (currentQuestionIndex == 0) GameViewModel.INTERVAL_BEFORE_GAME_START_IN_SECOND * 1000 else 0,
				easing = LinearEasing
			)
		)
	}

	MbProgressBar(
		progress = { progress.value },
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
