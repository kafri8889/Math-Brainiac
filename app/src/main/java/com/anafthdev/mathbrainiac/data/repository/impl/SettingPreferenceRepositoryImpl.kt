package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import com.anafthdev.mathbrainiac.model.SettingPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingPreferenceRepositoryImpl @Inject constructor(
	private val mbPreferenceDataSource: MbPreferenceDataSource
): SettingPreferenceRepository {

	override val settingPreference: Flow<SettingPreference>
		get() = mbPreferenceDataSource.settingPreference.map {
			SettingPreference(it.soundEnabled, it.vibrationEnabled, it.useSystemFontEnabled, GameInputMethod.entries[it.gameInputMethod])
		}

	override suspend fun setSoundEnabled(enabled: Boolean) {
		mbPreferenceDataSource.setSoundEnabled(enabled)
	}

	override suspend fun setVibrationEnabled(enabled: Boolean) {
		mbPreferenceDataSource.setVibrationEnabled(enabled)
	}

	override suspend fun setUseSystemFontEnabled(enabled: Boolean) {
		mbPreferenceDataSource.setUseSystemFontEnabled(enabled)
	}

	override suspend fun setGameInputMethod(inputMethod: com.anafthdev.mathbrainiac.foundation.common.GameInputMethod) {
		mbPreferenceDataSource.setGameInputMethod(inputMethod)
	}
}
