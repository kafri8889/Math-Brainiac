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

    val defaultDiscount: Int
        get() = when (this) {
            Single -> 0
            Medium -> 15
            Large -> 25
        }

    val amount: Int
        get() = when (this) {
            Single -> 1
            Medium -> 5
            Large -> 10
        }

    /**
     * Calculate price of power up when buy this pack
     * @param price price of single power up
     * @param discount discount of power up in percent
     */
    fun calculatePrice(price: Int, discount: Int): Int {
        val totalPrice = price * amount
        return if (discount > 0) totalPrice - (totalPrice * (discount.toFloat()/100)).toInt() else totalPrice
    }
}
