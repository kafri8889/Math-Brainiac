package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import com.anafthdev.mathbrainiac.data.DivisionStyle
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.data.ModuloStyle
import com.anafthdev.mathbrainiac.data.MultiplicationStyle
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import kotlinx.parcelize.Parcelize

@Parcelize
data class SettingPreference(
	val soundEnabled: Boolean = false,
	val vibrationEnabled: Boolean = false,
	val useSystemFontEnabled: Boolean = false,
	val gameInputMethod: GameInputMethod = GameInputMethod.Numpad,
	val language: Language = Language.English,
	val styleMultiplication: MultiplicationStyle = MultiplicationStyle.Times,
	val styleDivision: DivisionStyle = DivisionStyle.Slash,
	val styleModulo: ModuloStyle = ModuloStyle.Bmod,
	val styleMatrix: MatrixStyle = MatrixStyle.Rect
): Parcelable
