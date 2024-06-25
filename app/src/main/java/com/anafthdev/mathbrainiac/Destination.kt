package com.anafthdev.mathbrainiac

import com.anafthdev.common.GameCategory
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

    /**
     * @param gameCategory The category of the game as ordinal [GameCategory.ordinal]
     */
    @Serializable
    data class GameOverview(val gameCategory: Int): Destination()

}
