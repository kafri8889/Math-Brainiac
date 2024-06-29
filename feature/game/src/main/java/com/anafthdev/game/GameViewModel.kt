package com.anafthdev.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.common.base.BaseViewModel
import com.anafthdev.game.session.GameSession
import dagger.hilt.android.lifecycle.HiltViewModel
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

	private val gameSession = GameSession()

	val gameSessionState = gameSession.gameSessionState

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

	fun startSession() {
		viewModelScope.launch {
			gameSession.start(
				gameDifficulty = state.value.gameDifficulty,
				gameCategory = state.value.gameCategory
			)
		}
	}

}
