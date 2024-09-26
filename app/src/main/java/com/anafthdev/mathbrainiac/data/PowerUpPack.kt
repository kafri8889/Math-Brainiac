package com.anafthdev.mathbrainiac.data

import com.anafthdev.mathbrainiac.R

enum class PowerUpPack {
    Single,
    Medium,
    Large;

    val packTextResId: Int
        get() = when (this) {
            Single -> R.string.power_up_pack_single
            Medium -> R.string.power_up_pack_medium
            Large -> R.string.power_up_pack_large
        }
}
