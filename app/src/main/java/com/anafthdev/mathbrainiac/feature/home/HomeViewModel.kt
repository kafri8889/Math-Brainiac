package com.anafthdev.mathbrainiac.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.UserPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.model.UserCredential
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val powerUpPreferenceRepository: PowerUpPreferenceRepository,
    private val userPreferenceRepository: UserPreferenceRepository,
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
            userPreferenceRepository.userPreference.collectLatest { pref ->
                updateState {
                    copy(
                        userPreference = pref
                    )
                }
            }
        }

        viewModelScope.launch {
            powerUpPreferenceRepository.powerUpPreference.collectLatest { pref ->
                var mutablePref = pref
                var prefChanged = false

                if (System.currentTimeMillis() >= mutablePref.adFreeUntil) {
                    prefChanged = true
                    mutablePref = mutablePref.copy(
                        ownedAdFreeTime = 0,
                        adFreeFrom = 0,
                        adFreeUntil = 0
                    )
                }

                if (System.currentTimeMillis() >= mutablePref.xpDoublerUntil) {
                    prefChanged = true
                    mutablePref = mutablePref.copy(
                        xpDoublerFrom = 0,
                        xpDoublerUntil = 0
                    )
                }

                if (prefChanged) {
                    powerUpPreferenceRepository.setPowerUpPreference { mutablePref }
                }

                updateState {
                    copy(
                        isXpDoublerActive = mutablePref.isXpDoublerActive
                    )
                }
            }
        }
    }

}
