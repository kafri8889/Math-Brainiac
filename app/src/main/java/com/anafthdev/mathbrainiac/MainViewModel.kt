package com.anafthdev.mathbrainiac

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.model.SettingPreference
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
	private val settingPreferenceRepository: SettingPreferenceRepository
): ViewModel() {

	var settingPreference by mutableStateOf(SettingPreference())
		private set

	init {
		viewModelScope.launch {
			settingPreferenceRepository.settingPreference.collect { pref ->
				settingPreference = pref
			}
		}
	}
}
