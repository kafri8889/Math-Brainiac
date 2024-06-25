package com.anafthdev.game_overview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.common.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameOverviewViewModel @Inject constructor(
	savedStateHandle: SavedStateHandle
): BaseViewModel<GameOverviewState>(
	savedStateHandle = savedStateHandle,
	defaultState = GameOverviewState()
) {

	@OptIn(ExperimentalCoroutinesApi::class)
	private val argGameCategory = savedStateHandle.getStateFlow("gameCategory", 0).mapLatest {
		GameCategory.entries[it]
	}

	init {
		viewModelScope.launch {
			argGameCategory.collect { gameCategory ->
				updateState {
					copy(
						gameCategory = gameCategory
					)
				}
			}
		}
	}

	fun setGameDifficulty(gameDifficulty: GameDifficulty) {
		updateState {
			copy(
				gameDifficulty = gameDifficulty
			)
		}
	}
}
