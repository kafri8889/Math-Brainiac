package com.anafthdev.mathbrainiac.foundation.uicomponent

import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme

private class BooleanPreviewParameter: PreviewParameterProvider<Boolean> {
	override val values: Sequence<Boolean>
		get() = sequenceOf(true, false)
}

@Preview(showBackground = true)
@Composable
private fun MbRadioButtonPreview(
	@PreviewParameter(BooleanPreviewParameter::class) selected: Boolean
) {
	MathBrainiacTheme {
		MbRadioButton(
			selected = selected,
			onClick = null
		)
	}
}

/**
 * @param selected whether this radio button is selected or not
 * @param onClick called when this radio button is clicked. If `null`, then this radio button will
 *   not be interactable, unless something else handles its input events and updates its state.
 * @param modifier the [Modifier] to be applied to this radio button
 * @param enabled controls the enabled state of this radio button. When `false`, this component will
 *   not respond to user input, and it will appear visually disabled and disabled to accessibility
 *   services.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting [Interaction]s for this radio button. You can use this to change the radio button's
 *   appearance or preview the radio button in different states. Note that if `null` is provided,
 *   interactions will still happen internally.
 */
@Composable
fun MbRadioButton(
	selected: Boolean,
	onClick: (() -> Unit)?,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	interactionSource: MutableInteractionSource? = null,
) {
	RadioButton(
		selected = selected,
		onClick = onClick,
		modifier = modifier,
		enabled = enabled,
		interactionSource = interactionSource,
		colors = RadioButtonDefaults.colors(
			selectedColor = MbTheme.colorScheme.primary
		)
	)
}
