package com.anafthdev.mathbrainiac.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.extension.asSp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbSwitch

private class BooleanPreviewParameter: PreviewParameterProvider<Boolean> {
	override val values: Sequence<Boolean>
		get() = sequenceOf(true, false)
}

@Preview(showSystemUi = true)
@Composable
private fun SettingScreenPreview() {

	var state by remember { mutableStateOf(SettingState()) }

	MathBrainiacTheme {
		SettingScreenContent(
			state = state,
			onSoundChange = { state = state.copy(settingPreference = state.settingPreference.copy(soundEnabled = it)) },
			onVibrationChange = { state = state.copy(settingPreference = state.settingPreference.copy(vibrationEnabled = it)) },
			onUseSystemFontChange = { state = state.copy(settingPreference = state.settingPreference.copy(useSystemFontEnabled = it)) },
			onGameInputMethodChange = { state = state.copy(settingPreference = state.settingPreference.copy(gameInputMethod = it)) },
			modifier = Modifier
				.padding(16.dp)
				.fillMaxSize()
		)
	}
}

@Preview(showBackground = true)
@Composable
private fun InputMethodPreview(@PreviewParameter(BooleanPreviewParameter::class) selected: Boolean) {
	MathBrainiacTheme {
		ConstraintLayout(
			constraintSet = ConstraintSet {
				val (
					numpad,
					multipleChoice
				) = createRefsFor("numpad", "multipleChoice")

				constrain(numpad) {
					top.linkTo(parent.top)
					start.linkTo(parent.start)
				}

				constrain(multipleChoice) {
					top.linkTo(numpad.top)
					start.linkTo(numpad.end, margin = 16.dp)
					bottom.linkTo(numpad.bottom)

					height = Dimension.fillToConstraints
				}
			},
			modifier = Modifier
				.padding(16.dp)
		) {
			MiniNumpad(
				selected = selected,
				onClick = {},
				modifier = Modifier
					.layoutId("numpad")
			)

			MiniMultipleChoice(
				selected = !selected,
				onClick = {},
				modifier = Modifier
					.layoutId("multipleChoice")
			)
		}
	}
}

@Composable
fun SettingScreen(
	viewModel: SettingViewModel,
	modifier: Modifier = Modifier
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	// TODO: Tambahin setting buat milih style,
	//  - perkalian: \times, \cdot, \bullet, *
	//  - pembagian: \, \div

	SettingScreenContent(
		state = state,
		onSoundChange = viewModel::setSoundEnabled,
		onVibrationChange = viewModel::setVibrationEnabled,
		onUseSystemFontChange = viewModel::setUseSystemFontEnabled,
		onGameInputMethodChange = viewModel::setGameInputMethod,
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.padding(16.dp)
			.fillMaxSize()
	)
}

@Composable
private fun SettingScreenContent(
	state: SettingState,
	modifier: Modifier = Modifier,
	onSoundChange: (Boolean) -> Unit,
	onVibrationChange: (Boolean) -> Unit,
	onUseSystemFontChange: (Boolean) -> Unit,
	onGameInputMethodChange: (com.anafthdev.mathbrainiac.foundation.common.GameInputMethod) -> Unit
) {

	LazyColumn(
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		item {
			BaseSettingItem(
				modifier = Modifier
					.fillMaxWidth()
			) {
				Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.padding(12.dp)
				) {
					Text(
						text = stringResource(id = R.string.input_method),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
					)

					Text(
						text = stringResource(id = R.string.select_the_input_method),
						style = MaterialTheme.typography.bodySmall,
						fontWeight = FontWeight.Normal,
						maxLines = 3,
						overflow = TextOverflow.Ellipsis
					)

					ConstraintLayout(
						constraintSet = ConstraintSet {
							val (
								numpad,
								multipleChoice
							) = createRefsFor("numpad", "multipleChoice")

							constrain(numpad) {
								top.linkTo(parent.top)
								start.linkTo(parent.start)
							}

							constrain(multipleChoice) {
								top.linkTo(numpad.top)
								start.linkTo(numpad.end, margin = 16.dp)
								bottom.linkTo(numpad.bottom)

								height = Dimension.fillToConstraints
							}
						}
					) {
						MiniNumpad(
							selected = state.settingPreference.gameInputMethod == com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.Numpad,
							onClick = { onGameInputMethodChange(com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.Numpad) },
							modifier = Modifier
								.layoutId("numpad")
						)

						MiniMultipleChoice(
							selected = state.settingPreference.gameInputMethod == com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.MultipleChoice,
							onClick = { onGameInputMethodChange(com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.MultipleChoice) },
							modifier = Modifier
								.layoutId("multipleChoice")
						)
					}
				}
			}
		}
		
		item {
			SwitchSettingItem(
				title = stringResource(id = R.string.sound),
				summary = stringResource(id = R.string.enable_or_disable_sound),
				checked = state.settingPreference.soundEnabled,
				onCheckedChange = onSoundChange,
				modifier = Modifier
					.fillParentMaxWidth()
			)
		}

		item {
			SwitchSettingItem(
				title = stringResource(id = R.string.vibration),
				summary = stringResource(id = R.string.enable_or_disable_vibration),
				checked = state.settingPreference.vibrationEnabled,
				onCheckedChange = onVibrationChange,
				modifier = Modifier
					.fillParentMaxWidth()
			)
		}

		item {
			SwitchSettingItem(
				title = stringResource(id = R.string.use_system_font),
				summary = stringResource(id = R.string.enable_or_disable_system_font),
				checked = state.settingPreference.useSystemFontEnabled,
				onCheckedChange = onUseSystemFontChange,
				modifier = Modifier
					.fillParentMaxWidth()
			)
		}
	}
}

@Composable
private fun BaseSettingItem(
	modifier: Modifier = Modifier,
	content: @Composable RowScope.() -> Unit
) {
	Row(
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		content = content,
		modifier = modifier
			.clip(RoundedCornerShape(16.dp))
			.background(MbTheme.colorScheme.primaryContainer)
	)
}

@Composable
private fun SwitchSettingItem(
	title: String,
	summary: String,
	checked: Boolean,
	modifier: Modifier = Modifier,
	onCheckedChange: (Boolean) -> Unit
) {
	BaseSettingItem(modifier) {
		Row(
			horizontalArrangement = Arrangement.spacedBy(8.dp),
			modifier = Modifier
				.padding(12.dp)
		) {
			Column(
				verticalArrangement = Arrangement.spacedBy(8.dp),
				modifier = Modifier
					.weight(1f)
			) {
				Text(
					text = title,
					style = MaterialTheme.typography.titleMedium,
					fontWeight = FontWeight.Bold,
					maxLines = 2,
					overflow = TextOverflow.Ellipsis
				)

				Text(
					text = summary,
					style = MaterialTheme.typography.bodySmall,
					fontWeight = FontWeight.Normal,
					maxLines = 3,
					overflow = TextOverflow.Ellipsis
				)
			}

			MbSwitch(
				checked = checked,
				onCheckedChange = onCheckedChange
			)
		}
	}
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MiniNumpad(
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {

	val borderColor = if (selected) MbTheme.colorScheme.primary else MbTheme.colorScheme.secondary
	val textColor = if (selected) MbTheme.colorScheme.primary else MbTheme.colorScheme.textDark

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.clip(RoundedCornerShape(12.dp))
			.border(
				1.5.dp,
				borderColor,
				RoundedCornerShape(12.dp)
			)
			.background(MaterialTheme.colorScheme.background)
			.then(modifier)
			.clickable { onClick() }
	) {
		FlowRow(
			horizontalArrangement = Arrangement.spacedBy(4.dp),
			verticalArrangement = Arrangement.spacedBy(4.dp),
			maxItemsInEachRow = 3,
			modifier = Modifier
				.padding(16.dp)
		) {
			repeat(12) { i ->
				val padContainerColor = when (i) {
					9 -> MaterialTheme.colorScheme.background
					11 -> MbTheme.colorScheme.green
					else -> MbTheme.colorScheme.primary
				}

				val padBorderColor = when (i) {
					9 -> MbTheme.colorScheme.red
					else -> MbTheme.colorScheme.secondary
				}

				val padContent: @Composable BoxScope.() -> Unit = {
					when (i) {
						9 -> {
							Box(contentAlignment = Alignment.Center) {
								Text(
									text = "${i + 1}",
									style = MaterialTheme.typography.labelSmall,
									fontWeight = FontWeight.Medium,
									fontSize = MaterialTheme.typography.labelSmall.fontSize.asSp(true),
									modifier = Modifier
										.alpha(0f)
								)

								Icon(
									painter = painterResource(id = R.drawable.ic_remove),
									contentDescription = null,
									tint = MbTheme.colorScheme.red,
									modifier = Modifier
										.size(12.dp)
								)
							}
						}
						11 -> {
							Box(contentAlignment = Alignment.Center) {
								Text(
									text = "${i + 1}",
									style = MaterialTheme.typography.labelSmall,
									fontWeight = FontWeight.Medium,
									fontSize = MaterialTheme.typography.labelSmall.fontSize.asSp(true),
									modifier = Modifier
										.alpha(0f)
								)

								Icon(
									painter = painterResource(id = R.drawable.ic_check),
									contentDescription = null,
									tint = MaterialTheme.colorScheme.background,
									modifier = Modifier
										.size(12.dp)
								)
							}
						}
						else -> {
							Text(
								text = "${i + 1}",
								style = MaterialTheme.typography.labelSmall,
								fontWeight = FontWeight.Medium,
								fontSize = MaterialTheme.typography.labelSmall.fontSize.asSp(true)
							)
						}
					}
				}

				Box(
					contentAlignment = Alignment.Center,
					content = padContent,
					modifier = Modifier
						.widthIn(min = 32.dp)
						.border(1.dp, padBorderColor, CircleShape)
						.background(padContainerColor, CircleShape)
						.padding(horizontal = 8.dp, vertical = 4.dp)
				)
			}
		}

		Text(
			text = stringResource(id = R.string.numpad),
			style = MaterialTheme.typography.bodySmall,
			color = textColor
		)

		Spacer(modifier = Modifier.height(8.dp))
	}

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MiniMultipleChoice(
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {

	val borderColor = if (selected) MbTheme.colorScheme.primary else MbTheme.colorScheme.secondary
	val textColor = if (selected) MbTheme.colorScheme.primary else MbTheme.colorScheme.textDark

	Column(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = Modifier
			.clip(RoundedCornerShape(12.dp))
			.border(
				1.5.dp,
				borderColor,
				RoundedCornerShape(12.dp)
			)
			.background(MaterialTheme.colorScheme.background)
			.aspectRatio(1f, matchHeightConstraintsFirst = true)
			then(modifier)
			.clickable { onClick() }
	) {
		FlowRow(
			verticalArrangement = Arrangement.spacedBy(4.dp),
			horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
			maxItemsInEachRow = 2,
			modifier = Modifier
				.padding(16.dp)
				.fillMaxWidth()
		) {
			repeat(4) { i ->
				Box(
					contentAlignment = Alignment.Center,
					modifier = Modifier
						.fillMaxWidth(0.4f)
						.clip(RoundedCornerShape(8.dp))
						.border(1.5.dp, MbTheme.colorScheme.secondary, RoundedCornerShape(8.dp))
						.padding(vertical = 8.dp)
				) {
					Text(
						text = "${(i + 1) * ((i + 1) * 13) / 2}",
						style = MaterialTheme.typography.labelSmall,
						fontWeight = FontWeight.Medium,
						fontSize = MaterialTheme.typography.labelSmall.fontSize.asSp(true),
					)
				}
			}
		}

		Spacer(modifier = Modifier.weight(1f))

		Text(
			text = stringResource(id = R.string.multiple_choice),
			style = MaterialTheme.typography.bodySmall,
			color = textColor
		)

		Spacer(modifier = Modifier.height(8.dp))
	}
}
