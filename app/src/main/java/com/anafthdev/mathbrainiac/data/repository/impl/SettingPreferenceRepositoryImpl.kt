package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.DivisionStyle
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.data.ModuloStyle
import com.anafthdev.mathbrainiac.data.MultiplicationStyle
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.ProtoSettingPreference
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
			SettingPreference(
				it.soundEnabled,
				it.vibrationEnabled,
				it.useSystemFontEnabled,
				GameInputMethod.entries[it.gameInputMethod],
				Language.entries[it.language],
				MultiplicationStyle.entries[it.styleMultiplication],
				DivisionStyle.entries[it.styleDivision],
				ModuloStyle.entries[it.styleModulo],
				MatrixStyle.entries[it.styleMatrix]
			)
		}

	override suspend fun setSoundEnabled(enabled: (SettingPreference) -> Boolean) {
		mbPreferenceDataSource.setSoundEnabled { enabled(it.toSettingPreference()) }
	}

	override suspend fun setVibrationEnabled(enabled: (SettingPreference) -> Boolean) {
		mbPreferenceDataSource.setVibrationEnabled { enabled(it.toSettingPreference()) }
	}

	override suspend fun setUseSystemFontEnabled(enabled: (SettingPreference) -> Boolean) {
		mbPreferenceDataSource.setUseSystemFontEnabled { enabled(it.toSettingPreference()) }
	}

	override suspend fun setGameInputMethod(inputMethod: (SettingPreference) -> GameInputMethod) {
		mbPreferenceDataSource.setGameInputMethod { inputMethod(it.toSettingPreference()) }
	}

	override suspend fun setLanguage(language: (SettingPreference) -> Language) {
		mbPreferenceDataSource.setLanguage { language(it.toSettingPreference()) }
	}

	override suspend fun setMultiplicationStyle(style: (SettingPreference) -> MultiplicationStyle) {
		mbPreferenceDataSource.setMultiplicationStyle { style(it.toSettingPreference()) }
	}

	override suspend fun setDivisionStyle(style: (SettingPreference) -> DivisionStyle) {
		mbPreferenceDataSource.setDivisionStyle { style(it.toSettingPreference()) }
	}

	override suspend fun setModuloStyle(style: (SettingPreference) -> ModuloStyle) {
		mbPreferenceDataSource.setModuloStyle { style(it.toSettingPreference()) }
	}

	override suspend fun setMatrixStyle(style: (SettingPreference) -> MatrixStyle) {
		mbPreferenceDataSource.setMatrixStyle { style(it.toSettingPreference()) }
	}
}

private fun ProtoSettingPreference.toSettingPreference(): SettingPreference {
	return SettingPreference(
		soundEnabled = soundEnabled,
		vibrationEnabled = vibrationEnabled,
		useSystemFontEnabled = useSystemFontEnabled,
		gameInputMethod = GameInputMethod.entries[gameInputMethod]
	)
}
