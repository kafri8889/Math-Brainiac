package com.anafthdev.home

import androidx.lifecycle.SavedStateHandle
import com.anafthdev.common.base.BaseViewModel
import com.anafthdev.model.UserCredential
import com.anafthdev.model.UserPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle
): BaseViewModel<HomeState>(
    defaultState = HomeState(),
    savedStateHandle = savedStateHandle
) {

    init {
        updateState {
            copy(
                userCredential = UserCredential(
                    "Fei QinYuan",
                    "https://pbs.twimg.com/media/Dl_E6FLU4AAyQXo.jpg",
                ),
                userPreference = UserPreference(
                    10200,
                    5000
                )
            )
        }
    }

}