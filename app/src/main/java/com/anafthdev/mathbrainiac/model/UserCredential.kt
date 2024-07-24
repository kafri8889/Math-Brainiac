package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class UserCredential(
    val username: String,
    val profileUrl: String
): Parcelable
