package com.anafthdev.mathbrainiac.feature.home

import androidx.lifecycle.SavedStateHandle
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.model.UserCredential
import com.anafthdev.mathbrainiac.model.UserPreference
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
