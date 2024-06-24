package com.anafthdev.setting

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.model.UserPreference
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Immutable
data class SettingState(
	val userPreference: @RawValue UserPreference = UserPreference(0, 0)
): Parcelable
