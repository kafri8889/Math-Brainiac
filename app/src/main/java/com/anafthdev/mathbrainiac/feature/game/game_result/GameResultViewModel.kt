package com.anafthdev.mathbrainiac.feature.game.game_result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameResultState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameResultState()
) {

    private val isNewHighScore: Flow<Boolean> = savedStateHandle.getStateFlow("isNewHighScore", false)
    private val isGameValid: Flow<Boolean> = savedStateHandle.getStateFlow("isGameValid", true)

    init {
        viewModelScope.launch {
            isNewHighScore.collectLatest { isNewHighScore ->
                updateState {
                    copy(
                        isNewHighScore = isNewHighScore
                    )
                }
            }
        }

        viewModelScope.launch {
            isGameValid.collectLatest { isGameValid ->
                updateState {
                    copy(
                        isGameValid = isGameValid
                    )
                }
            }
        }
    }

}
