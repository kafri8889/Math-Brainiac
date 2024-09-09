package com.anafthdev.mathbrainiac.model

import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod

data class SettingPreference(
	val soundEnabled: Boolean = false,
	val vibrationEnabled: Boolean = false,
	val useSystemFontEnabled: Boolean = false,
	val gameInputMethod: GameInputMethod = GameInputMethod.Numpad,
	val language: Language = Language.English
)
