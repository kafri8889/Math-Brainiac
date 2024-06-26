package com.anafthdev.game_overview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.common.base.BaseViewModel
import com.anafthdev.data.repository.HighScoreRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameOverviewViewModel @Inject constructor(
	private val highScoreRepository: HighScoreRepository,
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
			combine(
				argGameCategory,
				highScoreRepository.highScore
			) { gameCategory, highScore ->
				gameCategory to highScore
			}.collect { (gameCategory, highScore) ->
				updateState {
					copy(
						gameCategory = gameCategory,
						highScore = when (gameCategory) {
							GameCategory.FractionSimplification -> highScore.fractionSimplification
							GameCategory.BalancedEquations -> highScore.balancedEquations
							GameCategory.SequencePatterns -> highScore.sequencePatterns
							GameCategory.RapidCalculations -> highScore.rapidCalculations
							GameCategory.Trigonometry -> highScore.trigonometry
							else -> 0
						}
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
