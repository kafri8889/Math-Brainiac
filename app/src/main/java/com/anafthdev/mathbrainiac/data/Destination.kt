package com.anafthdev.mathbrainiac.data

import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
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

    /**
     * @param gameCategory The category of the game
     * @param gameDifficulty The difficulty of the game
     * @param answerRecords The [AnswerRecord] list as JSON
     * @param questions The [Question] list as JSON
     */
    @Serializable
    data class GameResult(
        val gameCategory: GameCategory,
        val gameDifficulty: GameDifficulty,
        val answerRecords: String,
        val questions: String
    ): Destination()

}
