package com.anafthdev.mathbrainiac.feature.settings

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val settingPreferenceRepository: SettingPreferenceRepository,
    savedStateHandle: SavedStateHandle
): com.anafthdev.mathbrainiac.foundation.base.BaseViewModel<SettingState>(
	savedStateHandle = savedStateHandle,
	defaultState = SettingState()
) {

	init {
		viewModelScope.launch {
			settingPreferenceRepository.settingPreference.collect {
				updateState {
					copy(settingPreference = it)
				}
			}
		}
	}

	fun setSoundEnabled(enabled: Boolean) {
		viewModelScope.launch {
			settingPreferenceRepository.setSoundEnabled { enabled }
		}
	}

	fun setVibrationEnabled(enabled: Boolean) {
		viewModelScope.launch {
			settingPreferenceRepository.setVibrationEnabled { enabled }
		}
	}

	fun setUseSystemFontEnabled(enabled: Boolean) {
		viewModelScope.launch {
			settingPreferenceRepository.setUseSystemFontEnabled { enabled }
		}
	}

	fun setGameInputMethod(inputMethod: GameInputMethod) {
		viewModelScope.launch {
			settingPreferenceRepository.setGameInputMethod { inputMethod }
		}
	}

	fun setLanguage(language: Language) {
		viewModelScope.launch {
			settingPreferenceRepository.setLanguage { language }
		}
	}

}
