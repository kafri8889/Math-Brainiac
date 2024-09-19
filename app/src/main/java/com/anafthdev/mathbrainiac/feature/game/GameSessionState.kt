package com.anafthdev.mathbrainiac.feature.game

import android.os.Parcelable
import androidx.compose.runtime.Immutable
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
	val currentQuestionIndex: Int = 0,
	val correctAnswerCount: Int = 0
): Parcelable
