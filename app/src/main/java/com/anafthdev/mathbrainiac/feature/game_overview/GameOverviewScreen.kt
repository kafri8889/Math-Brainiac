package com.anafthdev.mathbrainiac.feature.game_overview

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbIconButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbRadioButton
import com.anafthdev.mathbrainiac.foundation.uicomponent.MbTopAppBar

@Preview(showSystemUi = true)
@Composable
private fun GameOverviewScreenPreview() {
	var state by remember { mutableStateOf(GameOverviewState().copy(com.anafthdev.mathbrainiac.foundation.common.GameCategory.SequencePatterns)) }

	MathBrainiacTheme {
		GameOverviewScreenContent(
			state = state,
			onGameDifficultyChanged = { state = state.copy(gameDifficulty = it) },
			onNavigationIconClicked = {},
			onStartClicked = { _, _ -> },
			onInfoClicked = {}
		)
	}
}

@Composable
fun GameOverviewScreen(
	viewModel: GameOverviewViewModel,
	modifier: Modifier = Modifier,
	onNavigationIconClicked: () -> Unit,
	onStartClicked: (difficulty: com.anafthdev.mathbrainiac.foundation.common.GameDifficulty, category: com.anafthdev.mathbrainiac.foundation.common.GameCategory) -> Unit
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	GameOverviewScreenContent(
		state = state,
		onGameDifficultyChanged = viewModel::setGameDifficulty,
		onNavigationIconClicked = onNavigationIconClicked,
		onStartClicked = onStartClicked,
		onInfoClicked = {},
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.fillMaxSize()
	)
}

@Composable
private fun GameOverviewScreenContent(
    state: GameOverviewState,
    modifier: Modifier = Modifier,
    onGameDifficultyChanged: (com.anafthdev.mathbrainiac.foundation.common.GameDifficulty) -> Unit,
    onNavigationIconClicked: () -> Unit,
    onStartClicked: (difficulty: com.anafthdev.mathbrainiac.foundation.common.GameDifficulty, category: com.anafthdev.mathbrainiac.foundation.common.GameCategory) -> Unit,
    onInfoClicked: () -> Unit
) {
	LazyColumn(
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(16.dp),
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
		}

		item {
			Text(
				text = stringResource(id = state.gameCategory.longDescription),
				style = MaterialTheme.typography.bodyMedium,
				textAlign = TextAlign.Justify,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			)
		}

		if (state.gameCategory != com.anafthdev.mathbrainiac.foundation.common.GameCategory.Random) {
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
						text = "${state.highScore} XP",
						style = MaterialTheme.typography.bodyMedium,
					)
				}
			}
		}

		item {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.SpaceBetween,
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			) {
				Text(
					text = stringResource(id = R.string.select_difficulty),
					style = MaterialTheme.typography.bodyMedium,
					modifier = Modifier
						.weight(1f)
				)

				IconButton(onClick = onInfoClicked) {
					Icon(
						painter = painterResource(id = R.drawable.ic_info_circle),
						contentDescription = null
					)
				}
			}

			for (difficulty in com.anafthdev.mathbrainiac.foundation.common.GameDifficulty.entries) {
				Row(
					horizontalArrangement = Arrangement.spacedBy(16.dp),
					verticalAlignment = Alignment.CenterVertically,
					modifier = Modifier
						.fillParentMaxWidth(0.92f)
						.clickable(
							interactionSource = remember { MutableInteractionSource() },
							indication = null,
							onClick = {
								onGameDifficultyChanged(difficulty)
							}
						)
				) {
					MbRadioButton(
						selected = state.gameDifficulty == difficulty,
						onClick = {
							onGameDifficultyChanged(difficulty)
						}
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
		}

		item {
			MbButton(
				onClick = {
					onStartClicked(state.gameDifficulty, state.gameCategory)
				},
				modifier = Modifier
					.fillParentMaxWidth(0.92f)
			) {
				Text(text = stringResource(id = R.string.start))
			}
		}
	}
}
