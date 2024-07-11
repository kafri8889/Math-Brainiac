package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.SettingPreference
import kotlinx.coroutines.flow.Flow

interface SettingPreferenceRepository {

	val settingPreference: Flow<SettingPreference>

	suspend fun setSoundEnabled(enabled: Boolean)

	suspend fun setVibrationEnabled(enabled: Boolean)

	suspend fun setUseSystemFontEnabled(enabled: Boolean)

	suspend fun setGameInputMethod(inputMethod: com.anafthdev.mathbrainiac.foundation.common.GameInputMethod)
}
