package com.anafthdev.mathbrainiac.feature.game.game_overview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.data.PowerUp
import com.anafthdev.mathbrainiac.feature.game.GameSessionViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbIconButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbRadioButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbSwitch
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar
import kotlin.time.Duration.Companion.seconds

@Preview(showSystemUi = true)
@Composable
private fun GameOverviewScreenPreview() {
	var state by remember { mutableStateOf(GameOverviewState().copy(GameCategory.SequencePatterns)) }

	MathBrainiacTheme {
		GameOverviewScreenContent(
			state = state,
			onGameDifficultyChanged = { state = state.copy(gameDifficulty = it) },
			onNavigationIconClicked = {},
			onEndlessModeToggled = {},
			onStartClicked = {}
		)
	}
}

@Composable
fun GameOverviewScreen(
	viewModel: GameOverviewViewModel,
	gameSessionViewModel: GameSessionViewModel,
	modifier: Modifier = Modifier,
	onNavigationIconClicked: () -> Unit,
	onStartClicked: () -> Unit
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	var gameHasStarted by remember { mutableStateOf(false) }
	var hasPopped by remember { mutableStateOf(false) }

	GameOverviewScreenContent(
		state = state,
		onGameDifficultyChanged = viewModel::setGameDifficulty,
		onEndlessModeToggled = viewModel::toggleEndlessMode,
		onNavigationIconClicked = {
			if (!hasPopped) {
				hasPopped = true
				onNavigationIconClicked()
			}
		},
		onStartClicked = {
			if (!gameHasStarted) {
				gameHasStarted = true
				// Beberapa kategori game ada model yang terlalu sulit atau terlalu mudah,
				// jadi timer waktu bisa di kostumisasi
				val timePerQuestion = when (state.gameCategory) {
					GameCategory.BalancedEquations -> GameDifficulty.Easy.timePerQuestion.seconds
					GameCategory.RapidCalculations -> GameDifficulty.Hard.timePerQuestion.seconds
					GameCategory.SequencePatterns -> GameDifficulty.Easy.timePerQuestion.seconds
					GameCategory.ModuloArithmetic -> GameDifficulty.Hard.timePerQuestion.seconds
					GameCategory.Matrix -> GameDifficulty.Easy.timePerQuestion.seconds
					else -> state.gameDifficulty.timePerQuestion.seconds
				}

				gameSessionViewModel.startSession(state.gameDifficulty, state.gameCategory, timePerQuestion, state.isEndlessModeEnabled)
				onStartClicked()
			}
		},
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.fillMaxSize()
	)
}

@Composable
private fun GameOverviewScreenContent(
	state: GameOverviewState,
	modifier: Modifier = Modifier,
	onGameDifficultyChanged: (GameDifficulty) -> Unit,
	onEndlessModeToggled: (Boolean) -> Unit,
	onNavigationIconClicked: () -> Unit,
	onStartClicked: () -> Unit
) {

	var selectedDifficulty by rememberSaveable {
		mutableStateOf(GameDifficulty.Easy)
	}

	LazyColumn(
		horizontalAlignment = Alignment.CenterHorizontally,
		modifier = modifier
	) {
		item {
			MbTopAppBar(
				title = {
					Text(
						text = stringResource(state.gameCategory.localizedName),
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
				}
			)

			Spacer(modifier = Modifier.height(16.dp))
		}

		item {
			Text(
				text = stringResource(id = state.gameCategory.longDescription),
				style = MaterialTheme.typography.bodyMedium,
				textAlign = TextAlign.Justify,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			)

			Spacer(modifier = Modifier.height(16.dp))
		}

		item {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			) {
				Icon(
					painter = painterResource(id = R.drawable.ic_cup),
					contentDescription = null
				)

				Text(
					text = stringResource(id = R.string.high_score),
					style = MaterialTheme.typography.bodyMedium,
					modifier = Modifier
						.weight(1f)
						.padding(horizontal = 16.dp)
				)

				Text(
					text = "${state.highScore}",
					style = MaterialTheme.typography.bodyMedium,
				)
			}

			Spacer(modifier = Modifier.height(16.dp))
		}

		item {
			Text(
				text = stringResource(id = R.string.select_difficulty),
				style = MaterialTheme.typography.titleMedium,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			)
		}

		items(
			items = GameDifficulty.entries,
			key = { it.name }
		) { gameDifficulty ->

			val selected = remember(selectedDifficulty) {
				selectedDifficulty == gameDifficulty
			}

			GameDifficultyEntry(
				selected = { selected },
				difficulty = gameDifficulty,
				onClick = {
					selectedDifficulty = gameDifficulty
					onGameDifficultyChanged(selectedDifficulty)
				},
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			)
		}

		item {
			Spacer(modifier = Modifier.height(16.dp))
		}

		item {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
					.clip(RoundedCornerShape(16.dp))
					.background(MbTheme.colorScheme.primaryContainer)
					.padding(8.dp)
			) {
				Text(
					text = stringResource(R.string.endless_mode),
					style = MaterialTheme.typography.titleMedium,
					modifier = Modifier.weight(1f)
				)

				MbSwitch(
					checked = state.isEndlessModeEnabled,
					onCheckedChange = { isChecked ->
						onEndlessModeToggled(isChecked)
					}
				)
			}
		}

		item {
			Spacer(modifier = Modifier.height(16.dp))
		}

		if (state.isXpDoublerActive) {
			item {
				Row(
					verticalAlignment = Alignment.CenterVertically,
					horizontalArrangement = Arrangement.spacedBy(8.dp),
					modifier = Modifier
						.fillParentMaxWidth(0.92f)
				) {
					Image(
						painter = painterResource(R.drawable.ic_xp_doubler),
						contentDescription = null,
						modifier = Modifier
							.size(24.dp)
					)

					Text(
						text = stringResource(R.string.xp_doubler_active),
						style = MaterialTheme.typography.titleMedium,
						color = PowerUp.XpDoubler.primaryColor
					)
				}
			}

			item {
				Spacer(modifier = Modifier.height(16.dp))
			}
		}

		item {
			MbButton(
				onClick = onStartClicked,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			) {
				Text(text = stringResource(id = R.string.start))
			}

			Spacer(modifier = Modifier.height(16.dp))
		}
	}
}

@Composable
fun GameDifficultyEntry(
	selected: () -> Boolean,
	difficulty: GameDifficulty,
	modifier: Modifier = Modifier,
	onClick: () -> Unit
) {

	Row(
		horizontalArrangement = Arrangement.spacedBy(16.dp),
		verticalAlignment = Alignment.CenterVertically,
		modifier = modifier
			.clickable(
				interactionSource = remember { MutableInteractionSource() },
				indication = null,
				onClick = onClick
			)
	) {
		MbRadioButton(
			selected = selected(),
			onClick = onClick
		)

		Text(
			text = stringResource(id = difficulty.localizedName),
			style = MaterialTheme.typography.bodyMedium,
			modifier = Modifier
				.weight(1f)
		)

		Text(
			text = "x${difficulty.xpMultiplier} XP",
			style = MaterialTheme.typography.bodyMedium
		)
	}
}
