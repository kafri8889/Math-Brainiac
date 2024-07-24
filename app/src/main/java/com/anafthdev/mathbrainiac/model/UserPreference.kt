package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserPreference(
    val xp: Long,
    val coins: Int
): Parcelable
