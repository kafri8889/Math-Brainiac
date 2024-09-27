package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

@Preview
@Composable
private fun TrueOrFalsePadPreview() {
	MathBrainiacTheme {
		TrueOrFalsePad(
			onFalseClicked = {},
			onTrueClicked = {},
			modifier = Modifier
				.fillMaxWidth()
		)
	}
}

/**
 * @param isCorrect if `true`, FalsePad color opacity will be reduced,
 * if `false`, TruePad color opacity will be reduced, otherwise both color opacity will not be reduced
 */
@Composable
fun TrueOrFalsePad(
    modifier: Modifier = Modifier,
	isCorrect: Boolean? = null,
	correctAnswer: Boolean? = null,
	enableClick: Boolean = true,
	trueContainerColor: Color = MbTheme.colorScheme.green,
    trueContentColor: Color = MbTheme.colorScheme.textLight,
    falseContainerColor: Color = MbTheme.colorScheme.red,
    falseContentColor: Color = MbTheme.colorScheme.textLight,
    onFalseClicked: () -> Unit,
    onTrueClicked: () -> Unit
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.SpaceAround,
		modifier = modifier
	) {
		PadContainer(
			contentColor = falseContentColor.copy(if (isCorrect == false && correctAnswer == true) 0.42f else 1f),
			containerColor = falseContainerColor.copy(if (isCorrect == false && correctAnswer == true) 0.42f else 1f),
			enableClick = enableClick,
			painter = painterResource(id = R.drawable.ic_close),
			onClick = onFalseClicked
		)

		PadContainer(
			contentColor = trueContentColor.copy(if (isCorrect == false && correctAnswer == false) 0.42f else 1f),
			containerColor = trueContainerColor.copy(if (isCorrect == false && correctAnswer == false) 0.42f else 1f),
			enableClick = enableClick,
			painter = painterResource(id = R.drawable.ic_check),
			onClick = onTrueClicked
		)
	}
}

@Composable
private fun PadContainer(
	contentColor: Color,
	containerColor: Color,
	painter: Painter,
	modifier: Modifier = Modifier,
	enableClick: Boolean = true,
	onClick: () -> Unit
) {
	Box(
		contentAlignment = Alignment.Center,
		modifier = modifier
			.sizeIn(
				minWidth = SIZE,
				minHeight = SIZE
			)
			.clip(CircleShape)
			.background(containerColor)
			.clickable(
				enabled = enableClick,
				onClick = onClick
			)
	) {
		Icon(
			painter = painter,
			contentDescription = null,
			tint = contentColor,
			modifier = Modifier
				.size(ICON_SIZE)
		)
	}
}

private val SIZE = 96.dp
private val ICON_SIZE = 32.dp
