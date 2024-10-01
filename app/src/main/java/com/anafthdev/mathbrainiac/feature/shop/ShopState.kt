package com.anafthdev.mathbrainiac.feature.shop

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.data.PowerUpPack
import com.anafthdev.mathbrainiac.model.PowerUpPreference
import kotlinx.parcelize.Parcelize
import kotlin.time.Duration

@Immutable
@Parcelize
data class ShopState(
    val coins: Int = 0,
    val powerUpPreference: PowerUpPreference = PowerUpPreference(),
    val adFreeTimeLeft: Duration = Duration.ZERO,
    val xpDoublerTimeLeft: Duration = Duration.ZERO,
    val singlePowerUpPackDiscount: Int = PowerUpPack.Single.defaultDiscount,
    val mediumPowerUpPackDiscount: Int = PowerUpPack.Medium.defaultDiscount,
    val largePowerUpPackDiscount: Int = PowerUpPack.Large.defaultDiscount,
): Parcelable
