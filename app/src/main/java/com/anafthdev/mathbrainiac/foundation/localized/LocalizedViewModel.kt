package com.anafthdev.mathbrainiac.foundation.localized

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LocalizedViewModel @Inject constructor(
    private val settingPreferenceRepository: SettingPreferenceRepository
): ViewModel() {

    private val _language = MutableStateFlow<Language?>(null)
    val language: StateFlow<Language?> = _language

    init {
        viewModelScope.launch {
            settingPreferenceRepository.settingPreference.collectLatest { pref ->
                _language.emit(pref.language)
            }
        }
    }

    fun setLanguage(language: Language) {
        viewModelScope.launch {
            settingPreferenceRepository.setLanguage { language }
        }
    }

}
