package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * @property ownedAdFreeTime The number of owned ad free time, max is 1
 */
@Parcelize
@Serializable
@Immutable
data class PowerUpPreference(
    val ownedAdFreeTime: Int = 0,
    val ownedXpDoubler: Int = 0,
    val ownedExtraLife: Int = 0,
    val ownedTimeFreeze: Int = 0,
    val adFreeFrom: Long = 0L,
    val adFreeUntil: Long = 0L,
    val xpDoublerFrom: Long = 0L,
    val xpDoublerUntil: Long = 0L
): Parcelable {
    val isAdFree: Boolean
        get() = ownedAdFreeTime > 0 && adFreeUntil > 0

    val isXpDoublerActive: Boolean
        get() = xpDoublerUntil > 0
}
