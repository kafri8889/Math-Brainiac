package com.anafthdev.mathbrainiac.feature.game_result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.foundation.common.Quint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameResultState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameResultState()
) {

    private val gameCategory: Flow<GameCategory> = savedStateHandle
        .getStateFlow<GameCategory?>("gameCategory", null)
        .filterNotNull()

    private val gameDifficulty: Flow<GameDifficulty> = savedStateHandle
        .getStateFlow<GameDifficulty?>("gameDifficulty", null)
        .filterNotNull()

    private val questionCount: Flow<Int> = savedStateHandle.getStateFlow("questionCount", 0)
    private val correctAnswerCount: Flow<Int> = savedStateHandle.getStateFlow("correctAnswerCount", 0)
    private val isNewHighScore: Flow<Boolean> = savedStateHandle.getStateFlow("isNewHighScore", false)
    private val score: Flow<Int> = savedStateHandle.getStateFlow("score", 0)
    private val xp: Flow<Int> = savedStateHandle.getStateFlow("xp", 0)

    init {
        viewModelScope.launch {
            combine(
                questionCount,
                correctAnswerCount,
                isNewHighScore,
                score,
                xp
            ) { questionCount, correctAnswerCount, isNewHighScore, score, xp ->
                Quint(questionCount, correctAnswerCount, isNewHighScore, score, xp)
            }.collectLatest { (questionCount, correctAnswerCount, isNewHighScore, score, xp) ->
                updateState {
                    copy(
                        correctAnswer = correctAnswerCount,
                        wrongAnswer = questionCount - correctAnswerCount,
                        isNewHighScore = isNewHighScore,
                        scores = score,
                        coins = correctAnswerCount,
                        xp = xp
                    )
                }
            }
        }

        viewModelScope.launch {
            gameDifficulty.collectLatest { difficulty ->
                updateState {
                    copy(
                        gameDifficulty = difficulty
                    )
                }
            }
        }

        viewModelScope.launch {
            gameCategory.collectLatest { category ->
                updateState {
                    copy(
                        gameCategory = category
                    )
                }
            }
        }
    }

}
