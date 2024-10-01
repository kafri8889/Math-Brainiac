package com.anafthdev.mathbrainiac.feature.game.game_overview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.repository.HighScoreRepository
import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameOverviewViewModel @Inject constructor(
	powerUpPreferenceRepository: PowerUpPreferenceRepository,
    private val highScoreRepository: HighScoreRepository,
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameOverviewState>(
	savedStateHandle = savedStateHandle,
	defaultState = GameOverviewState()
) {

	private val argGameCategory = savedStateHandle.getStateFlow("gameCategory", GameCategory.FractionSimplification)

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
							GameCategory.TrueOrFalse -> highScore.trueOrFalse
							GameCategory.ModuloArithmetic -> highScore.moduloArithmetic
							GameCategory.Matrix -> highScore.matrix
//							GameCategory.Trigonometry -> highScore.trigonometry
						}
					)
				}
			}
		}

		viewModelScope.launch {
			powerUpPreferenceRepository.powerUpPreference.collectLatest { pref ->
				updateState {
					copy(
						isXpDoublerActive = pref.isXpDoublerActive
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

	fun toggleEndlessMode(enabled: Boolean) {
		updateState {
			copy(
				isEndlessModeEnabled = enabled
			)
		}
	}
}
