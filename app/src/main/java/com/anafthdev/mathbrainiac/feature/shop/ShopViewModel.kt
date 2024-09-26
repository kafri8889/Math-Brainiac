package com.anafthdev.mathbrainiac.feature.shop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.PowerUp
import com.anafthdev.mathbrainiac.data.PowerUpPack
import com.anafthdev.mathbrainiac.data.repository.UserPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val userPreferenceRepository: UserPreferenceRepository,
    savedStateHandle: SavedStateHandle
): BaseViewModel<ShopState>(
    savedStateHandle = savedStateHandle,
    defaultState = ShopState()
) {

    init {
        viewModelScope.launch {
            userPreferenceRepository.userPreference.collect { userPreference ->
                updateState {
                    copy(
                        coins = userPreference.coins
                    )
                }
            }
        }
    }

    fun buyPowerUp(powerUp: PowerUp, pack: PowerUpPack) {

    }
}
