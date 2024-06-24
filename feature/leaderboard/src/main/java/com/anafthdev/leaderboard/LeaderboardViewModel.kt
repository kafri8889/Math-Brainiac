package com.anafthdev.leaderboard

import androidx.lifecycle.SavedStateHandle
import com.anafthdev.common.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
	savedStateHandle: SavedStateHandle
): BaseViewModel<LeaderboardState>(
	savedStateHandle = savedStateHandle,
	defaultState = LeaderboardState()
) {

}
