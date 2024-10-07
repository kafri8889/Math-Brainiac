package com.anafthdev.mathbrainiac.feature.game.game_result

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.data.PowerUp
import com.anafthdev.mathbrainiac.feature.game.GameSessionState
import com.anafthdev.mathbrainiac.feature.game.GameSessionViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.extension.fadeMarquee
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.AnimatedTextByChar
import com.anafthdev.mathbrainiac.foundation.uicomponent.MathView
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import com.anafthdev.mathbrainiac.model.Session
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Preview(showBackground = true)
@Composable
fun GameResultScreenPreview() {
    MathBrainiacTheme {
        GameResultScreenContent(
            state = GameResultState(),
            gameSessionState = GameSessionState(),
            onPlayAgainClick = {},
            onHomeClick = {},
            session = null,
            questions = persistentListOf(),
            answerRecords = persistentListOf(),
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Composable
fun GameResultScreen(
    viewModel: GameResultViewModel,
    gameSessionViewModel: GameSessionViewModel,
    onPlayAgainClick: (GameCategory) -> Unit,
    onHomeClick: () -> Unit
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val gameSessionState by gameSessionViewModel.state.collectAsStateWithLifecycle()

    val session by gameSessionViewModel.currentSession.collectAsStateWithLifecycle()
    val questions by gameSessionViewModel.questions.collectAsStateWithLifecycle()
    val answerRecords by gameSessionViewModel.answerRecords.collectAsStateWithLifecycle()

    var hasNavigate by rememberSaveable { mutableStateOf(false) }

    BackHandler(!hasNavigate) {
        hasNavigate = true

        gameSessionViewModel.stopSession()
        onHomeClick()
    }

    Box {
        GameResultScreenContent(
            state = state,
            session = session,
            questions = questions,
            answerRecords = answerRecords,
            gameSessionState = gameSessionState,
            onHomeClick = {
                gameSessionViewModel.stopSession()

                if (!hasNavigate) {
                    hasNavigate = true
                    onHomeClick()
                }
            },
            onPlayAgainClick = {
                if (!hasNavigate) {
                    hasNavigate = true
                    gameSessionViewModel.stopSession {
                        onPlayAgainClick(
                            session?.gameCategory ?: GameCategory.FractionSimplification
                        )
                        this
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        )

        if (state.isNewHighScore) {
            val composition by rememberLottieComposition(
                LottieCompositionSpec.Asset("lottie/confetti.json")
            )

            LottieAnimation(
                composition = composition,
                speed = 0.6f,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .zIndex(1f)
            )
        }
    }

}

@Composable
private fun GameResultScreenContent(
    state: GameResultState,
    session: Session?,
    gameSessionState: GameSessionState,
    questions: ImmutableList<Question>,
    answerRecords: ImmutableList<AnswerRecord>,
    modifier: Modifier = Modifier,
    onPlayAgainClick: () -> Unit,
    onHomeClick: () -> Unit
) {

    var doubleXp by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(gameSessionState.isXpDoublerActive) {
        if (gameSessionState.isXpDoublerActive) {
            delay(1.seconds)
            doubleXp = true
        }
    }

    LazyColumn(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }

        item {
            val composition by rememberLottieComposition(
                LottieCompositionSpec.Asset(
                    if (state.isNewHighScore) "lottie/cup_2_animated.json" else "lottie/cup_animated.json"
                )
            )

            LottieAnimation(
                composition = composition,
                speed = 0.6f,
                iterations = if (state.isNewHighScore) Int.MAX_VALUE else 1,
                modifier = Modifier
                    .size(128.dp)
            )
        }

        item {
            Text(
                text = stringResource(
                    id = if (state.isNewHighScore) R.string.new_high_score
                    else R.string.scores
                ),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = (session?.score ?: 0).toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
        }

        item {
            val textColor by animateColorAsState(
                targetValue = if (doubleXp) PowerUp.XpDoubler.primaryColor else MbTheme.colorScheme.textDark,
                animationSpec = tween(256),
                label = "score_text_color"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_mb_coin),
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "+${gameSessionState.correctAnswerCount}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )

                Spacer(modifier = Modifier.width(16.dp))

                AnimatedContent(
                    label = "doubleXp",
                    targetState = doubleXp,
                    transitionSpec = {
                        fadeIn(
                            animationSpec = tween(256)
                        ) togetherWith fadeOut(
                            animationSpec = tween(256)
                        )
                    }
                ) { isDouble ->
                    Image(
                        painter = painterResource(
                            id = if (isDouble) R.drawable.ic_xp_doubler else R.drawable.ic_xp
                        ),
                        contentDescription = null,
                        modifier = Modifier
                            .size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "+",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                )

                AnimatedTextByChar(
                    text = (session?.xp ?: 0).let {
                        if (doubleXp) it * 2 else it
                    }.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                )

                Text(
                    text = " XP",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = textColor
                    )
                )

                if (doubleXp) Spacer(Modifier.width(8.dp))

                AnimatedVisibility(
                    visible = doubleXp,
                    label = "double_xp_text",
                    enter = scaleIn(
                        animationSpec = tween(256)
                    ),
                    exit = scaleOut(
                        animationSpec = tween(256)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                width = 1.dp,
                                color = PowerUp.XpDoubler.primaryColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                    ) {
                        Text(
                            text = "x2",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = textColor
                            ),
                            modifier = Modifier
                                .padding(8.dp)
                        )
                    }
                }
            }
        }

        if (!state.isGameValid) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MbTheme.colorScheme.red
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MbTheme.colorScheme.redContainer
                    ),
                    modifier = Modifier
                        .fillParentMaxWidth(0.92f)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.invalid_game),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "${stringResource(id = R.string.invalid_game_msg)} ≧◡≦",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Justify
                        )
                    }
                }
            }
        }

        if (state.isGameValid) {
            item {
                var currentQuestionIndex by rememberSaveable {
                    mutableIntStateOf(0)
                }

                val currentQuestion = remember(currentQuestionIndex) {
                    questions.getOrNull(currentQuestionIndex)
                }

                val currentAnswerRecord = remember(currentQuestion, currentQuestionIndex, answerRecords) {
                    if (currentQuestion != null) {
                        answerRecords.find { it.questionId == currentQuestion.id }
                    } else answerRecords.getOrNull(currentQuestionIndex)
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillParentMaxWidth(0.92f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MbTheme.colorScheme.primaryContainer)
                        .border(1.dp, MbTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.correct_answer),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Text(
                            text = gameSessionState.correctAnswerCount.toString(),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.wrong_answer),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )

                        Text(
                            text = "${questions.size - gameSessionState.correctAnswerCount}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    HorizontalDivider(
                        color = MbTheme.colorScheme.secondary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (questions.isNotEmpty()) {
                        ResultView(
                            question = currentQuestion?.question ?: "",
                            userAnswer = buildString {
                                val answer = currentAnswerRecord?.answer ?: ""

                                append(
                                    if (session?.gameCategory == GameCategory.TrueOrFalse) stringResource(
                                        if (answer == "true") R.string.true_txt else R.string.false_txt
                                    ) else answer
                                )
                            },
                            correctAnswer = buildString {
                                val answer = currentQuestion?.correctAnswer ?: ""

                                append(
                                    if (session?.gameCategory == GameCategory.TrueOrFalse) stringResource(
                                        if (answer == "true") R.string.true_txt else R.string.false_txt
                                    ) else answer
                                )
                            },
                            gameCategory = session?.gameCategory ?: GameCategory.FractionSimplification,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .fillMaxWidth()
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .fillMaxWidth()
                    ) {
                        MbButton(
                            enabled = currentQuestionIndex > 0,
                            onClick = {
                                if (currentQuestionIndex > 0) currentQuestionIndex--
                            },
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            Text(
                                text = stringResource(id = R.string.previous),
                                maxLines = 1,
                                modifier = Modifier
                                    .fadeMarquee(edgeWidth = 0.dp)
                            )
                        }

                        MbButton(
                            enabled = currentQuestionIndex < questions.size - 1,
                            onClick = {
                                if (currentQuestionIndex < questions.size - 1) currentQuestionIndex++
                            },
                            modifier = Modifier
                                .weight(1f)
                        ) {
                            Text(
                                text = stringResource(id = R.string.next),
                                maxLines = 1,
                                modifier = Modifier
                                    .fadeMarquee(edgeWidth = 0.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillParentMaxWidth(0.92f)
            ) {
                MbButton(
                    onClick = onHomeClick,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_home),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.contentColorOf(MbTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(id = R.string.home)
                    )
                }

                MbButton(
                    onClick = onPlayAgainClick,
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_rotate_left),
                        contentDescription = null,
                        tint = MbTheme.colorScheme.contentColorOf(MbTheme.colorScheme.primary)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = stringResource(id = R.string.play_again)
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

}

@Composable
private fun ResultView(
    question: String,
    userAnswer: String,
    correctAnswer: String,
    gameCategory: GameCategory,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MbTheme.colorScheme.primary
        )
    ) {
        ConstraintLayout(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .fillMaxWidth()
        ) {
            val (
                questionBar,
                userAnswerText,
                correctAnswerText,
                userAnswerBox,
                correctAnswerBox
            ) = createRefs()

            QuestionBar(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .fillMaxWidth()
                    .heightIn(max = if (gameCategory == GameCategory.Matrix) 112.dp else 64.dp)
                    .constrainAs(questionBar) {
                        top.linkTo(parent.top)
                        centerHorizontallyTo(parent)
                    }
            ) {
                MathView(
                    formula = question,
                    modifier = Modifier
                        .fillMaxSize()
                )
            }

            Text(
                text = stringResource(id = R.string.correct_answer),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .constrainAs(correctAnswerText) {
                        top.linkTo(questionBar.bottom)
                        centerHorizontallyTo(correctAnswerBox)
                    }
            )

            Text(
                text = stringResource(id = R.string.your_answer),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .padding(vertical = 8.dp)
                    .constrainAs(userAnswerText) {
                        top.linkTo(questionBar.bottom)
                        centerHorizontallyTo(userAnswerBox)
                    }
            )

            AnswerBox(
                latex = userAnswer,
                containerColor = if (userAnswer == correctAnswer) MbTheme.colorScheme.greenContainer else MbTheme.colorScheme.redContainer,
                borderColor = if (userAnswer == correctAnswer) MbTheme.colorScheme.green else MbTheme.colorScheme.red,
                boxMaxHeight = if (gameCategory == GameCategory.Matrix) 72.dp else 48.dp,
                modifier = Modifier
                    .constrainAs(userAnswerBox) {
                        top.linkTo(userAnswerText.bottom)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(correctAnswerBox.start)
                        width = Dimension.percent(0.44f)
                    }
            )

            AnswerBox(
                latex = correctAnswer,
                boxMaxHeight = if (gameCategory == GameCategory.Matrix) 72.dp else 48.dp,
                modifier = Modifier
                    .constrainAs(correctAnswerBox) {
                        top.linkTo(correctAnswerText.bottom)
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end)
                        start.linkTo(userAnswerBox.end)
                        width = Dimension.percent(0.44f)
                    }
            )
        }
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
    )
}

@Composable
fun AnswerBox(
    latex: String,
    modifier: Modifier = Modifier,
    boxMaxHeight: Dp = 48.dp,
    shape: Shape = RoundedCornerShape(8.dp),
    containerColor: Color = MbTheme.colorScheme.primaryContainer,
    borderColor: Color = MbTheme.colorScheme.secondary
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .sizeIn(
                maxHeight = boxMaxHeight
            )
            .clip(shape)
            .background(containerColor)
            .border(1.dp, borderColor, shape)
    ) {
        MathView(
            formula = latex,
            containerColor = containerColor,
            modifier = Modifier
                .fillMaxSize()
        )
    }
}
