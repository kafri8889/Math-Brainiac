package com.anafthdev.game_overview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.common.GameDifficulty
import com.anafthdev.ui.mb_component.MbIconButton
import com.anafthdev.ui.mb_component.MbTopAppBar
import com.anafthdev.ui.theme.MathBrainiacTheme

@Preview
@Composable
private fun GameOverviewScreenPreview() {
	var state by remember { mutableStateOf(GameOverviewState()) }

	MathBrainiacTheme {
		GameOverviewScreenContent(
			state = state,
			onGameDifficultyChanged = { state = state.copy(gameDifficulty = it) },
			onNavigationIconClicked = {},
			onStartClicked = {}
		)
	}
}

@Composable
fun GameOverviewScreen(
	viewModel: GameOverviewViewModel,
	modifier: Modifier = Modifier,
	onNavigationIconClicked: () -> Unit
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	GameOverviewScreenContent(
		state = state,
		onGameDifficultyChanged = viewModel::setGameDifficulty,
		onNavigationIconClicked = onNavigationIconClicked,
		onStartClicked = {},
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
	onNavigationIconClicked: () -> Unit,
	onStartClicked: () -> Unit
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
						text = stringResource(state.gameCategory.localizedName)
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
	}
}
