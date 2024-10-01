package com.anafthdev.mathbrainiac.data

import androidx.compose.ui.graphics.Color
import com.anafthdev.mathbrainiac.R
import com.anafthdev.mathbrainiac.foundation.theme.mbTextDark

enum class PowerUp {
    AdFreeTime,
    XpDoubler,
    ExtraLife,
    TimeFreeze;

    val iconResId: Int
        get() = when (this) {
            AdFreeTime -> R.drawable.ic_remove_ad
            XpDoubler -> R.drawable.ic_xp_doubler
            ExtraLife -> R.drawable.ic_extra_life
            TimeFreeze -> R.drawable.ic_timer_pause
        }

    val titleResId: Int
        get() = when (this) {
            AdFreeTime -> R.string.power_up_ad_free_time_title
            XpDoubler -> R.string.power_up_xp_doubler_title
            ExtraLife -> R.string.power_up_extra_life_title
            TimeFreeze -> R.string.power_up_time_freeze_title
        }

    val descriptionResId: Int
        get() = when (this) {
            AdFreeTime -> R.string.power_up_ad_free_time_desc
            XpDoubler -> R.string.power_up_xp_doubler_desc
            ExtraLife -> R.string.power_up_extra_life_desc
            TimeFreeze -> R.string.power_up_time_freeze_desc
        }

    val mediumIconResId: Int
        get() = when (this) {
            AdFreeTime -> R.drawable.ic_remove_ad
            XpDoubler -> R.drawable.ic_xp_doubler_medium_pack
            ExtraLife -> R.drawable.ic_extra_life_medium_pack
            TimeFreeze -> R.drawable.ic_timer_pause_medium_pack
        }

    val largeIconResId: Int
        get() = when (this) {
            AdFreeTime -> R.drawable.ic_remove_ad
            XpDoubler -> R.drawable.ic_xp_doubler_large_pack
            ExtraLife -> R.drawable.ic_extra_life_large_pack
            TimeFreeze -> R.drawable.ic_timer_pause_large_pack
        }

    val defaultPrice: Int
        get() = when (this) {
            AdFreeTime -> 80
            XpDoubler -> 60
            ExtraLife -> 25
            TimeFreeze -> 10
        }

    val primaryColor: Color
        get() = when (this) {
            AdFreeTime -> Color(0xffEB5151)
            XpDoubler -> Color(0xff435efa)
            ExtraLife -> Color(0xffF65252)
            TimeFreeze -> Color(0xffCD63FE)
        }

    val secondaryColor: Color
        get() = when (this) {
            AdFreeTime -> Color(0xffffa1a1)
            XpDoubler -> Color(0xffc7cde8)
            ExtraLife -> Color(0xffFFA798)
            TimeFreeze -> Color(0xffE7B5FF)
        }

    val onSecondaryColor: Color
        get() = when (this) {
            AdFreeTime -> mbTextDark
            XpDoubler -> mbTextDark
            ExtraLife -> mbTextDark
            TimeFreeze -> mbTextDark
        }
}
