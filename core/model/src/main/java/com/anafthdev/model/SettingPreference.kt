package com.anafthdev.model

import com.anafthdev.common.GameInputMethod

data class SettingPreference(
	val soundEnabled: Boolean = false,
	val vibrationEnabled: Boolean = false,
	val useSystemFontEnabled: Boolean = false,
	val gameInputMethod: GameInputMethod = GameInputMethod.Numpad
)
