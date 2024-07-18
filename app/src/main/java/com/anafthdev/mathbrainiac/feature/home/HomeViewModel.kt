package com.anafthdev.mathbrainiac.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.model.UserCredential
import com.anafthdev.mathbrainiac.model.UserPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val mbPreferenceDataSource: MbPreferenceDataSource,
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
                )
            )
        }

        viewModelScope.launch {
            mbPreferenceDataSource.userPreference.collectLatest { protoUserPreference ->
                updateState {
                    copy(
                        userPreference = UserPreference(
                            protoUserPreference.xp,
                            protoUserPreference.coins
                        )
                    )
                }
            }
        }
    }

}
