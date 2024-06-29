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
import timber.log.Timber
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

	private val gameSession = GameSession(viewModelScope)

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

		gameSession.setSessionListener(
			object : GameSession.SessionListener {
				override fun onTimeChanged(timeLeftInMillis: Long) {}
				override fun onTimeFinished() {
					nextQuestion()
				}

				override fun onGameFinished() {
					Timber.d("Game finished")
				}
			}
		)
	}

	fun checkAnswer(answer: String) {
		// TODO: Check answer

		nextQuestion()
	}

	fun startSession() {
		gameSession.start(
			gameDifficulty = state.value.gameDifficulty,
			gameCategory = state.value.gameCategory
		)
	}

	fun startTimer() {
		gameSession.startTimer()
	}

	fun nextQuestion() {
		gameSession.nextQuestion()
	}

}
