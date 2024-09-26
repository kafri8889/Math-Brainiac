package com.anafthdev.mathbrainiac.feature.shop

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize

@Immutable
@Parcelize
data class ShopState(
    val coins: Int = 0
): Parcelable
