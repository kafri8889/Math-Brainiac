package com.anafthdev.setting

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.anafthdev.ui.theme.MathBrainiacTheme

@Preview
@Composable
private fun SettingScreenPreview() {

	var state by remember { mutableStateOf(SettingState()) }

	MathBrainiacTheme {
		SettingScreenContent(
			state = state,
			modifier = Modifier
				.fillMaxSize()
		)
	}
}

@Composable
fun SettingScreen(
	viewModel: SettingViewModel,
	modifier: Modifier = Modifier
) {

	val state by viewModel.state.collectAsStateWithLifecycle()

	SettingScreenContent(
		state = state,
		modifier = modifier
			.fillMaxSize()
	)
}

@Composable
private fun SettingScreenContent(
	state: SettingState,
	modifier: Modifier = Modifier
) {

	LazyColumn(
		modifier = modifier
	) {

	}
}
