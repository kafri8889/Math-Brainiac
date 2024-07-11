package com.anafthdev.mathbrainiac.feature.settings

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.model.SettingPreference
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Immutable
data class SettingState(
	val settingPreference: @RawValue SettingPreference = SettingPreference()
): Parcelable
