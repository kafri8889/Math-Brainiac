package com.anafthdev.mathbrainiac

import kotlinx.serialization.Serializable

@Serializable
sealed class Destination {

    @Serializable
    data object Home: Destination()

    @Serializable
    data object Leaderboard: Destination()

    @Serializable
    data object Settings: Destination()

    @Serializable
    data object Quiz: Destination()

}