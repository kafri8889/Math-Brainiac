package com.anafthdev.mathbrainiac.feature.game

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.parcelize.Parcelize

/**
 * @property gameDifficulty The difficulty level of the game
 * @property gameCategory The category of the game
 * @property answerRecords The list of answer records. Only available when game finished
 * @property timeLeft The time left in the current game session in second.
 * @property maxTime The maximum time allowed in the current game session in second.
 * @property currentQuestionIndex The current question index.
 * @property correctAnswerCount The number of correct answers in the current game session.
 * @property score The score gained by the player.
 * @property xp The XP gained by the player.
 */
@Parcelize
@Immutable
data class GameSessionState(
	val timeLeft: Int = 0,
	val maxTime: Int = 0,
	val isEndlessMode: Boolean = false,
	val questions: List<Question> = emptyList(),
	val answerRecords: List<AnswerRecord> = emptyList(),
	val currentQuestion: Question? = null,
	val currentQuestionIndex: Int = 0,
	val gameDifficulty: GameDifficulty = GameDifficulty.Easy,
	val gameCategory: GameCategory = GameCategory.FractionSimplification,
	val correctAnswerCount: Int = 0,
	val score: Int = 0,
	val xp: Int = 0
): Parcelable
