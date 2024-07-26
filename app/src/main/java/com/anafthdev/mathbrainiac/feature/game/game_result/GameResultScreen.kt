package com.anafthdev.mathbrainiac.feature.game.game_result

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.feature.game.GameSessionState
import com.anafthdev.mathbrainiac.feature.game.GameSessionViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton

@Preview(showBackground = true)
@Composable
fun GameResultScreenPreview() {
    MathBrainiacTheme {
        GameResultScreenContent(
            state = GameResultState(),
            gameSessionState = GameSessionState(),
            onPlayAgainClick = {},
            onHomeClick = {},
            modifier = Modifier
                .fillMaxSize()
        )
    }
}

@Preview
@Composable
private fun AnswerResultItemPreview() {
    MathBrainiacTheme {
        AnswerResultItem(
            correct = true,
            question = "1 + 1 = ?",
            userAnswer = "2",
            correctAnswer = "2",
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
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

    BackHandler {
        onHomeClick()
    }

    Box {
        GameResultScreenContent(
            state = state,
            gameSessionState = gameSessionState,
            onHomeClick = onHomeClick,
            onPlayAgainClick = {
                gameSessionViewModel.stopSession {
                    onPlayAgainClick(gameCategory)
                    this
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
    gameSessionState: GameSessionState,
    modifier: Modifier = Modifier,
    onPlayAgainClick: () -> Unit,
    onHomeClick: () -> Unit
) {

//    var isAnswerRecordExpanded by rememberSaveable {
//        mutableStateOf(false)
//    }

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
                text = gameSessionState.score.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium
                )
            )
        }

        item {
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

                Image(
                    painter = painterResource(id = R.drawable.ic_xp),
                    contentDescription = null
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "+${gameSessionState.xp} XP",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        item {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillParentMaxWidth(0.92f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MbTheme.colorScheme.primaryContainer)
                    .border(1.dp, MbTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
                    .animateContentSize()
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
                        text = "${gameSessionState.questions.size - gameSessionState.correctAnswerCount}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

//                HorizontalDivider(
//                    color = MbTheme.colorScheme.secondary
//                )
//
//                if (isAnswerRecordExpanded) {
//                    for (i in state.questions.indices) {
//                        key(state.questions[i].id) {
//                            AnswerResultItem(
//                                answeredQuestion = "",
//                                modifier = Modifier
//                                    .padding(horizontal = 8.dp)
//                                    .fillMaxWidth()
//                                    .align(Alignment.CenterHorizontally)
//                            )
//                        }
//                    }
//                }
//
//                IconButton(
//                    onClick = {
//                        isAnswerRecordExpanded = !isAnswerRecordExpanded
//                    },
//                    modifier = Modifier
//                        .align(Alignment.CenterHorizontally)
//                ) {
//                    Icon(
//                        painter = painterResource(id = R.drawable.ic_arrow_down),
//                        contentDescription = null
//                    )
//                }

                Spacer(modifier = Modifier.height(8.dp))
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
private fun AnswerResultItem(
    correct: Boolean,
    question: String,
    userAnswer: String,
    correctAnswer: String,
    modifier: Modifier = Modifier
) {

    val tint = if (correct) MbTheme.colorScheme.green else MbTheme.colorScheme.red
    val tintContainer = if (correct) MbTheme.colorScheme.greenContainer else MbTheme.colorScheme.redContainer

    Card(
        modifier = modifier,
        border = BorderStroke(
            width = 1.dp,
            color = tint
        ),
        colors = CardDefaults.cardColors(
            containerColor = tintContainer
        )
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .padding(8.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
            ) {
                MathViewWithText(
                    latex = question,
                    text = "Question: "
                )

                MathViewWithText(
                    latex = userAnswer,
                    text = "Your Answer: "
                )

                MathViewWithText(
                    latex = correctAnswer,
                    text = "Correct Answer: "
                )
            }

            AnswerCheckbox(
                checked = correct,
                containerColor = tintContainer,
                borderColor = Color.Transparent
            )
        }
    }

}

@Composable
private fun MathViewWithText(
    latex: String,
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "1 + 1 = 2",
            style = MaterialTheme.typography.bodyMedium
        )

//        MbMathView(
//            state = rememberMbMathState(latex),
//            textAlignment = Alignment.Start,
//            containerColor = MbTheme.colorScheme.primary,
//            modifier = Modifier
//                .height(48.dp)
//        )
    }
}

@Composable
fun AnswerCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = if (checked) MbTheme.colorScheme.green else MbTheme.colorScheme.red,
    borderColor: Color = tint,
    containerColor: Color = MaterialTheme.colorScheme.background,
    shape: Shape = RoundedCornerShape(8.dp),
    iconSize: Dp = 24.dp
) {

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = shape
            )
    ) {
        Icon(
            painter = painterResource(
                id = if (checked) R.drawable.ic_check else R.drawable.ic_close
            ),
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(4.dp)
                .size(iconSize)
        )
    }
}
