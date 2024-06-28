package com.anafthdev.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.common.base.BaseViewModel
import com.anafthdev.game.session.GameSessionState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
	savedStateHandle: SavedStateHandle
): BaseViewModel<GameState>(
	savedStateHandle = savedStateHandle,
	defaultState = GameState()
) {

	private val argGameDifficulty = savedStateHandle.getStateFlow("GameDifficulty", GameDifficulty.Easy)
	private val argGameCategory = savedStateHandle.getStateFlow("gameCategory", GameCategory.Random)

	// TODO: Migrate to explicit backing field feature in kotlin 2.0.0
	private val _gameSessionState = MutableStateFlow(GameSessionState())
	val gameSessionState: StateFlow<GameSessionState> = _gameSessionState

	init {
		viewModelScope.launch {
			combine(
				argGameDifficulty,
				argGameCategory
			) { difficulty, category ->
				difficulty to category
			}.collect { (difficulty, category) ->
				updateState {
					copy(
						gameDifficulty = difficulty,
						gameCategory = category,
					)
				}
			}
		}
	}

}
