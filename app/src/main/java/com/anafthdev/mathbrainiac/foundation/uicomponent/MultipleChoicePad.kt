package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePadDefaults.ANSWER_PAD_MAX_WIDTH
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePadDefaults.ANSWER_PAD_MIN_HEIGHT
import com.anafthdev.mathbrainiac.foundation.uicomponent.MultipleChoicePadDefaults.ANSWER_PAD_MIN_WIDTH
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Preview(device = "spec:width=392.7dp,height=850.9dp,dpi=440")
@Composable
private fun MultipleChoicePadPreview() {
	MathBrainiacTheme {
		MultipleChoicePad(
			answers = persistentListOf(
				"\\frac{1}{2}",
				"1",
				"\\frac{2}{3}",
				"\\frac{5}{4}"
			),
			onAnswerClicked = {},
			modifier = Modifier
				.fillMaxWidth()
		)
	}
}

/**
 * if [correctAnswer] and [selectedAnswer] is not null and [correctAnswer] and [selectedAnswer] is not equals.
 * Highlight [selectedAnswer] by red and [correctAnswer] by green. [correctAnswer] and [selectedAnswer]
 * can be used in endless mode.
 *
 * @param answers The list of answers as LaTeX string
 * @param correctAnswer The correct answer of the question
 * @param enableHighlight Whether to enable highlight for correct answer and wrong answer or not
 */
@Composable
fun MultipleChoicePad(
	answers: ImmutableList<String>,
	modifier: Modifier = Modifier,
	correctAnswer: String? = null,
	enableHighlight: Boolean = true,
	enableClick: Boolean = true,
	padHeight: Dp = ANSWER_PAD_MIN_HEIGHT,
	onAnswerClicked: (String) -> Unit
) {

	var isCorrect by remember { mutableStateOf<Boolean?>(null) }
	var selectedAnswer by remember { mutableStateOf<String?>(null) }

	LaunchedEffect(answers) {
		isCorrect = null
		selectedAnswer = null
	}

	LazyVerticalGrid(
		columns = GridCells.Fixed(2),
		userScrollEnabled = false,
		verticalArrangement = Arrangement.spacedBy(8.dp),
		horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
		modifier = modifier
	) {
		items(answers) { answer ->

			val mathState = rememberMbMathState(
				initialFormula = answer,
				initialTextSize = "72px",
			)

			LaunchedEffect(answer) {
				mathState.updateFormula(answer)
			}

			Box(
				contentAlignment = Alignment.TopStart,
				modifier = Modifier
					.sizeIn(
						minWidth = ANSWER_PAD_MIN_WIDTH,
						minHeight = ANSWER_PAD_MIN_HEIGHT,
						maxWidth = ANSWER_PAD_MAX_WIDTH
					)
					.height(padHeight)
					.clip(RoundedCornerShape(8.dp))
					.background(
						when {
							isCorrect == false && answer == correctAnswer && enableHighlight -> MbTheme.colorScheme.greenContainer
							isCorrect == false && selectedAnswer == answer && enableHighlight -> MbTheme.colorScheme.redContainer
							else -> MbTheme.colorScheme.primary
						}
					)
					.border(
						width = 1.dp,
						shape = RoundedCornerShape(8.dp),
						color = when {
							isCorrect == false && answer == correctAnswer && enableHighlight -> MbTheme.colorScheme.green
							isCorrect == false && selectedAnswer == answer && enableHighlight -> MbTheme.colorScheme.red
							else -> MbTheme.colorScheme.secondary
						}
					)
			) {
				MbMathView(
					containerColor = when {
						isCorrect == false && answer == correctAnswer && enableHighlight -> MbTheme.colorScheme.greenContainer
						isCorrect == false && selectedAnswer == answer && enableHighlight -> MbTheme.colorScheme.redContainer
						else -> MbTheme.colorScheme.primary
					},
					state = mathState,
					modifier = Modifier
						.matchParentSize()
						.padding(8.dp)
				)

				Box(
					modifier = Modifier
						.matchParentSize()
						.clickable(
							enabled = enableClick,
							onClick = {
								if (answer != correctAnswer) isCorrect = false
								selectedAnswer = answer
								onAnswerClicked(answer)
							}
						)
				)
			}
		}
	}
}

object MultipleChoicePadDefaults {

	val ANSWER_PAD_MAX_WIDTH = 72.dp
	val ANSWER_PAD_MIN_WIDTH = 56.dp
	val ANSWER_PAD_MIN_HEIGHT = 64.dp
}
