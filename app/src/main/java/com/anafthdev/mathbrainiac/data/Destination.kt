package com.anafthdev.mathbrainiac.data

import com.anafthdev.mathbrainiac.foundation.common.GameCategory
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
    data object Shop: Destination()

    @Serializable
    object GameNav {
        /**
         * @param gameCategory The category of the game
         */
        @Serializable
        data class GameOverview(val gameCategory: GameCategory): Destination()

        @Serializable
        data object Game: Destination()

        @Serializable
        data class GameResult(
            val isNewHighScore: Boolean,
            val isGameValid: Boolean
        ): Destination()
    }

}
