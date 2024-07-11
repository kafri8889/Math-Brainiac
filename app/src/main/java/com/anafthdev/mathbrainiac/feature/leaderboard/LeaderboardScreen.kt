package com.anafthdev.mathbrainiac.feature.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.mathbrainiac.foundation.theme.MathBrainiacTheme

@Preview
@Composable
private fun LeaderboardScreenPreview() {

	var state by remember { mutableStateOf(LeaderboardState()) }

	MathBrainiacTheme {
		LeaderboardScreenContent(
			state = state,
			modifier = Modifier
				.fillMaxSize()
		)
	}
}

@Composable
fun LeaderboardScreen(
	viewModel: LeaderboardViewModel,
	modifier: Modifier = Modifier
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	LeaderboardScreenContent(
		state = state,
		modifier = modifier
			.background(MaterialTheme.colorScheme.background)
			.fillMaxSize()
	)
}

@Composable
private fun LeaderboardScreenContent(
	state: LeaderboardState,
	modifier: Modifier = Modifier
) {

	LazyColumn(
		modifier = modifier
	) {

	}
}
