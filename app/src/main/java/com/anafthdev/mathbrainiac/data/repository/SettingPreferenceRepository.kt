package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import com.anafthdev.mathbrainiac.model.SettingPreference
import kotlinx.coroutines.flow.Flow

interface SettingPreferenceRepository {

	val settingPreference: Flow<SettingPreference>

	suspend fun setSoundEnabled(enabled: (SettingPreference) -> Boolean)

	suspend fun setVibrationEnabled(enabled: (SettingPreference) -> Boolean)

	suspend fun setUseSystemFontEnabled(enabled: (SettingPreference) -> Boolean)

	suspend fun setGameInputMethod(inputMethod: (SettingPreference) -> GameInputMethod)

	suspend fun setLanguage(language: (SettingPreference) -> Language)
}
