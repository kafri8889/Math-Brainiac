package com.anafthdev.setting

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.model.SettingPreference
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Immutable
data class SettingState(
	val settingPreference: @RawValue SettingPreference = SettingPreference()
): Parcelable
