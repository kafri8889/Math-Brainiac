package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

@Preview
@Composable
private fun MbProgressBarPreview() {
	MathBrainiacTheme {
		Column(
			verticalArrangement = Arrangement.spacedBy(8.dp)
		) {
			MbProgressBar(
				progress = { 0.4f },
				modifier = Modifier
					.fillMaxWidth()
			)

			MbProgressBar(
				progress = { 0.6f },
				modifier = Modifier
					.fillMaxWidth()
			) {
				Text(
					text = "18 Seconds"
				)
			}
		}
	}
}

/**
 * @param progress A function that returns the progress of the progress bar as a float between 0 and 1.
 * @param modifier The modifier to apply to the progress bar.
 * @param containerShape The shape of the progress bar container.
 * @param barShape The shape of the progress bar.
 * @param paddingValues The padding values to apply to the progress bar container.
 * @param containerColor The color of the progress bar container.
 * @param color The color of the progress bar.
 * @param borderStroke The border stroke to apply to the progress bar container.
 * @param content The content to be displayed within the progress bar.
 */
@Composable
fun MbProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    containerShape: Shape = RoundedCornerShape(6.dp),
    barShape: Shape = RoundedCornerShape(4.dp),
    paddingValues: PaddingValues = PaddingValues(4.dp),
    containerColor: Color = MbTheme.colorScheme.primaryContainer,
    color: Color = MbTheme.colorScheme.primary,
    borderStroke: BorderStroke = BorderStroke(
		width = 1.dp,
		color = MbTheme.colorScheme.secondary
	),
    animationSpec: AnimationSpec<Float> = tween(256),
    content: @Composable (BoxScope.() -> Unit)? = null
) {

	val progressAnimatable = remember {
		Animatable(progress())
	}

	LaunchedEffect(progress()) {
		progressAnimatable.animateTo(progress(), animationSpec)
	}

	MbProgressBarContainer(
		shape = containerShape,
		paddingValues = paddingValues,
		containerColor = containerColor,
		borderStroke = borderStroke,
		modifier = modifier
			.heightIn(MIN_HEIGHT)
	) {
		LinearProgressIndicator(
			progress = { progressAnimatable.value },
			trackColor = Color.Transparent,
			color = color,
			strokeCap = StrokeCap.Square,
			drawStopIndicator = {},
			modifier = Modifier
				.matchParentSize()
				.clip(barShape)
		)

		if (content != null) {
			Box(
				contentAlignment = Alignment.Center,
				modifier = Modifier
					.matchParentSize()
			) {
				ProvideTextStyle(
					value = MaterialTheme.typography.labelMedium.copy(
						fontWeight = FontWeight.Medium
					)
				) {
					content()
				}
			}
		}
	}

}

@Composable
private fun MbProgressBarContainer(
	shape: Shape,
	paddingValues: PaddingValues,
	containerColor: Color,
	borderStroke: BorderStroke,
	modifier: Modifier = Modifier,
	content: @Composable BoxScope.() -> Unit
) {
	Box(
		content = content,
		modifier = modifier
			.clip(shape)
			.border(borderStroke.width, borderStroke.brush, shape)
			.background(containerColor)
			.padding(paddingValues)
	)
}

private val MIN_HEIGHT = 24.dp
