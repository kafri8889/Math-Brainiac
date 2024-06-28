package com.anafthdev.mathbrainiac

import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import kotlinx.serialization.Serializable

@Serializable
sealed class Destination {

    @Serializable
    data object Home: Destination()

    @Serializable
    data object Leaderboard: Destination()

    @Serializable
    data object Settings: Destination()

    /**
     * @param gameCategory The category of the game
     */
    @Serializable
    data class GameOverview(val gameCategory: GameCategory): Destination()

    /**
     * @param gameCategory The category of the game
     * @param gameDifficulty The difficulty of the game
     */
    @Serializable
    data class Game(
        val gameCategory: GameCategory,
        val gameDifficulty: GameDifficulty
    ): Destination()

}
