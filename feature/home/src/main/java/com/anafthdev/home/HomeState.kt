package com.anafthdev.home

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.model.UserCredential
import com.anafthdev.model.UserPreference
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.RawValue

@Parcelize
@Immutable
data class HomeState(
    val userPreference: @RawValue UserPreference = UserPreference(0, 0),
    val userCredential: @RawValue UserCredential = UserCredential("", "")
): Parcelable
