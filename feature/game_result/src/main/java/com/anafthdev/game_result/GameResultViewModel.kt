package com.anafthdev.game_result

import androidx.lifecycle.SavedStateHandle
import com.anafthdev.common.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class GameResultViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<GameResultState>(
    savedStateHandle = savedStateHandle,
    defaultState = GameResultState()
) {



}
