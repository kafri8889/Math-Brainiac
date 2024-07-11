package com.anafthdev.mathbrainiac.feature.leaderboard

import androidx.lifecycle.SavedStateHandle
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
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
