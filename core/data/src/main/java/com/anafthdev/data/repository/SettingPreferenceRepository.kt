package com.anafthdev.data.repository

import com.anafthdev.common.GameInputMethod
import com.anafthdev.model.SettingPreference
import kotlinx.coroutines.flow.Flow

interface SettingPreferenceRepository {

	val settingPreference: Flow<SettingPreference>

	suspend fun setSoundEnabled(enabled: Boolean)

	suspend fun setVibrationEnabled(enabled: Boolean)

	suspend fun setUseSystemFontEnabled(enabled: Boolean)

	suspend fun setGameInputMethod(inputMethod: GameInputMethod)
}
