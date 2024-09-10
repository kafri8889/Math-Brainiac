package com.anafthdev.mathbrainiac.feature.settings

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalContext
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
import com.anafthdev.mathbrainiac.data.DivisionStyle
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.data.ModuloStyle
import com.anafthdev.mathbrainiac.data.MultiplicationStyle
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import com.anafthdev.mathbrainiac.foundation.extension.asSp
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbSwitch
import kotlinx.coroutines.launch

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
			onLanguageClicked = {},
			onMultiplicationStyleChange = {},
			onDivisionStyleChange = {},
			onModuloStyleChange = {},
			onMatrixStyleChange = {},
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingScreen(
	viewModel: SettingViewModel,
	modifier: Modifier = Modifier
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	val scope = rememberCoroutineScope()
	val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

	var isLanguageBottomSheetVisible by rememberSaveable { mutableStateOf(false) }

	BackHandler(isLanguageBottomSheetVisible) {
		isLanguageBottomSheetVisible = false
	}

	if (isLanguageBottomSheetVisible) {
		ModalBottomSheet(
			sheetState = bottomSheetState,
			shape = RoundedCornerShape(0),
			onDismissRequest = {
				isLanguageBottomSheetVisible = false
			}
		) {
			LanguageBottomSheet(
				selectedLanguage = state.settingPreference.language,
				onLanguageChange = { language ->
					viewModel.setLanguage(language)

					scope
						.launch { bottomSheetState.hide() }
						.invokeOnCompletion {
							if (!bottomSheetState.isVisible) {
								isLanguageBottomSheetVisible = false
							}
						}
				},
				modifier = Modifier
					.fillMaxWidth()
					.padding(16.dp)
			)
		}
	}

	SettingScreenContent(
		state = state,
		onSoundChange = viewModel::setSoundEnabled,
		onVibrationChange = viewModel::setVibrationEnabled,
		onUseSystemFontChange = viewModel::setUseSystemFontEnabled,
		onGameInputMethodChange = viewModel::setGameInputMethod,
		onMultiplicationStyleChange = viewModel::setMultiplicationStyle,
		onDivisionStyleChange = viewModel::setDivisionStyle,
		onModuloStyleChange = viewModel::setModuloStyle,
		onMatrixStyleChange = viewModel::setMatrixStyle,
		onLanguageClicked = {
			isLanguageBottomSheetVisible = true
		},
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.padding(16.dp)
			.fillMaxSize()
	)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SettingScreenContent(
	state: SettingState,
	modifier: Modifier = Modifier,
	onSoundChange: (Boolean) -> Unit,
	onVibrationChange: (Boolean) -> Unit,
	onUseSystemFontChange: (Boolean) -> Unit,
	onGameInputMethodChange: (GameInputMethod) -> Unit,
	onLanguageClicked: () -> Unit,
	onMultiplicationStyleChange: (MultiplicationStyle) -> Unit,
	onDivisionStyleChange: (DivisionStyle) -> Unit,
	onModuloStyleChange: (ModuloStyle) -> Unit,
	onMatrixStyleChange: (MatrixStyle) -> Unit
) {

	LazyColumn(
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
//		item {
//			BaseSettingItem(
//				modifier = Modifier
//					.fillMaxWidth()
//			) {
//				Column(
//					verticalArrangement = Arrangement.spacedBy(8.dp),
//					modifier = Modifier
//						.padding(12.dp)
//				) {
//					Text(
//						text = stringResource(id = R.string.input_method),
//						style = MaterialTheme.typography.titleMedium,
//						fontWeight = FontWeight.Bold,
//						maxLines = 2,
//						overflow = TextOverflow.Ellipsis
//					)
//
//					Text(
//						text = stringResource(id = R.string.select_the_input_method),
//						style = MaterialTheme.typography.bodySmall,
//						fontWeight = FontWeight.Normal,
//						maxLines = 3,
//						overflow = TextOverflow.Ellipsis
//					)
//
//					ConstraintLayout(
//						constraintSet = ConstraintSet {
//							val (
//								numpad,
//								multipleChoice
//							) = createRefsFor("numpad", "multipleChoice")
//
//							constrain(numpad) {
//								top.linkTo(parent.top)
//								start.linkTo(parent.start)
//							}
//
//							constrain(multipleChoice) {
//								top.linkTo(numpad.top)
//								start.linkTo(numpad.end, margin = 16.dp)
//								bottom.linkTo(numpad.bottom)
//
//								height = Dimension.fillToConstraints
//							}
//						}
//					) {
//						MiniNumpad(
//							selected = state.settingPreference.gameInputMethod == com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.Numpad,
//							onClick = { onGameInputMethodChange(com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.Numpad) },
//							modifier = Modifier
//								.layoutId("numpad")
//						)
//
//						MiniMultipleChoice(
//							selected = state.settingPreference.gameInputMethod == com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.MultipleChoice,
//							onClick = { onGameInputMethodChange(com.anafthdev.mathbrainiac.foundation.common.GameInputMethod.MultipleChoice) },
//							modifier = Modifier
//								.layoutId("multipleChoice")
//						)
//					}
//				}
//			}
//		}
//
//		item {
//			SwitchSettingItem(
//				title = stringResource(id = R.string.sound),
//				summary = stringResource(id = R.string.enable_or_disable_sound),
//				checked = state.settingPreference.soundEnabled,
//				onCheckedChange = onSoundChange,
//				modifier = Modifier
//					.fillParentMaxWidth()
//			)
//		}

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

		item {
			BasicSettingItem(
				title = stringResource(id = R.string.language),
				summary = stringResource(state.settingPreference.language.localizedName),
				modifier = Modifier
					.fillParentMaxWidth()
			) {
				IconButton(
					onClick = onLanguageClicked
				) {
					Icon(
						painter = painterResource(id = R.drawable.ic_arrow_right_new),
						contentDescription = null
					)
				}
			}
		}

		item {
			Text(
				text = stringResource(R.string.styles),
				style = MaterialTheme.typography.titleLarge.copy(
					fontWeight = FontWeight.Bold
				)
			)
		}

		item {
			BaseSettingItem(
				modifier = Modifier
					.fillParentMaxWidth()
			) {
				Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.padding(12.dp)
				) {
					Text(
						text = stringResource(R.string.multiplication),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
					)

					Text(
						text = stringResource(R.string.style_multiplication_summary),
						style = MaterialTheme.typography.bodySmall,
						fontWeight = FontWeight.Normal,
						maxLines = 3,
						overflow = TextOverflow.Ellipsis
					)

					FlowRow(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
						maxItemsInEachRow = 3,
						modifier = Modifier
							.fillMaxWidth()
					) {
						for (style in MultiplicationStyle.entries) {
							StylesItem(
								assetPath = style.previewAssetPath,
								selected = state.settingPreference.styleMultiplication == style,
								onClick = {
									onMultiplicationStyleChange(style)
								}
							)
						}
					}
				}
			}
		}

		item {
			BaseSettingItem(
				modifier = Modifier
					.fillParentMaxWidth()
			) {
				Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.padding(12.dp)
				) {
					Text(
						text = stringResource(R.string.division),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
					)

					Text(
						text = stringResource(R.string.style_division_summary),
						style = MaterialTheme.typography.bodySmall,
						fontWeight = FontWeight.Normal,
						maxLines = 3,
						overflow = TextOverflow.Ellipsis
					)

					FlowRow(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
						maxItemsInEachRow = 3,
						modifier = Modifier
							.fillMaxWidth()
					) {
						for (style in DivisionStyle.entries) {
							StylesItem(
								assetPath = style.previewAssetPath,
								selected = state.settingPreference.styleDivision == style,
								onClick = {
									onDivisionStyleChange(style)
								}
							)
						}
					}
				}
			}
		}

		item {
			BaseSettingItem(
				modifier = Modifier
					.fillParentMaxWidth()
			) {
				Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.padding(12.dp)
				) {
					Text(
						text = stringResource(R.string.modulo),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
					)

					Text(
						text = stringResource(R.string.style_modulo_summary),
						style = MaterialTheme.typography.bodySmall,
						fontWeight = FontWeight.Normal,
						maxLines = 3,
						overflow = TextOverflow.Ellipsis
					)

					FlowRow(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
						maxItemsInEachRow = 3,
						modifier = Modifier
							.fillMaxWidth()
					) {
						for (style in ModuloStyle.entries) {
							StylesItem(
								assetPath = style.previewAssetPath,
								selected = state.settingPreference.styleModulo == style,
								onClick = {
									onModuloStyleChange(style)
								}
							)
						}
					}
				}
			}
		}

		item {
			BaseSettingItem(
				modifier = Modifier
					.fillParentMaxWidth()
			) {
				Column(
					verticalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.padding(12.dp)
						.fillMaxWidth()
				) {
					Text(
						text = stringResource(R.string.matrix),
						style = MaterialTheme.typography.titleMedium,
						fontWeight = FontWeight.Bold,
						maxLines = 2,
						overflow = TextOverflow.Ellipsis
					)

					Text(
						text = stringResource(R.string.style_matrix_summary),
						style = MaterialTheme.typography.bodySmall,
						fontWeight = FontWeight.Normal,
						maxLines = 3,
						overflow = TextOverflow.Ellipsis
					)

					FlowRow(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalArrangement = Arrangement.spacedBy(8.dp),
						maxItemsInEachRow = 3,
						modifier = Modifier
							.fillMaxWidth()
					) {
						for (style in MatrixStyle.entries) {
							StylesItem(
								assetPath = style.previewAssetPath,
								selected = state.settingPreference.styleMatrix == style,
								onClick = {
									onMatrixStyleChange(style)
								}
							)
						}
					}
				}
			}
		}
	}
}

@Composable
private fun BaseSettingItem(
	modifier: Modifier = Modifier,
	content: @Composable BoxScope.() -> Unit
) {
	Box(
		content = content,
		modifier = modifier
			.clip(RoundedCornerShape(16.dp))
			.background(MbTheme.colorScheme.primaryContainer)
	)
}

@Composable
private fun BasicSettingItem(
	title: String,
	summary: String,
	modifier: Modifier = Modifier,
	valueContent: @Composable RowScope.() -> Unit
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

			valueContent()
		}
	}
}

@Composable
private fun SwitchSettingItem(
	title: String,
	summary: String,
	checked: Boolean,
	modifier: Modifier = Modifier,
	onCheckedChange: (Boolean) -> Unit
) {
	BasicSettingItem(title, summary, modifier) {
		MbSwitch(
			checked = checked,
			onCheckedChange = onCheckedChange
		)
	}
}

@Composable
private fun LanguageBottomSheet(
	selectedLanguage: Language,
	modifier: Modifier = Modifier,
	onLanguageChange: (Language) -> Unit
) {

	LazyColumn(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
		modifier = modifier
	) {
		items(Language.entries) { language ->
			if (language != Language.Undefined) {
				LanguageItem(
					selected = selectedLanguage == language,
					language = language,
					onClick = {
						onLanguageChange(language)
					},
					modifier = Modifier
						.fillParentMaxWidth()
				)
			}
		}
	}
}

@Composable
private fun StylesItem(
	assetPath: String,
	selected: Boolean,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {
	val context = LocalContext.current

	val borderColor = if (selected) MbTheme.colorScheme.primary2 else MbTheme.colorScheme.secondary
	val textColor = if (selected) MbTheme.colorScheme.primary2 else MbTheme.colorScheme.textDark

	val bitmap = remember(context) {
		BitmapFactory.decodeStream(context.assets.open(assetPath)).asImageBitmap()
	}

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
		Image(
			bitmap = bitmap,
			contentDescription = null,
			contentScale = ContentScale.None,
			colorFilter = ColorFilter.tint(textColor),
			modifier = Modifier
				.padding(12.dp)
				.sizeIn(minWidth = 96.dp, minHeight = 32.dp)
		)
	}
}

@Composable
private fun LanguageItem(
	selected: Boolean,
	language: Language,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {
	Card(
		onClick = onClick,
		modifier = modifier,
		shape = RoundedCornerShape(16.dp),
		border = if (selected) BorderStroke(
			width = 1.dp,
			color = MbTheme.colorScheme.secondary
		) else null,
		colors = CardDefaults.cardColors(
			containerColor = MbTheme.colorScheme.primary
		)
	) {
		Box(
			modifier = Modifier
				.padding(8.dp)
				.fillMaxWidth()
		) {
			RadioButton(
				selected = selected,
				onClick = onClick,
				modifier = Modifier
					.align(Alignment.CenterStart)
			)

			Text(
				text = stringResource(language.localizedName),
				style = MaterialTheme.typography.titleMedium,
				modifier = Modifier
					.align(Alignment.Center)
			)
		}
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
