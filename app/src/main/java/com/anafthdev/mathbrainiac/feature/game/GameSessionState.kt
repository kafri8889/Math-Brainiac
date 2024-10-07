package com.anafthdev.mathbrainiac.feature.game

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize

/**
 * @property timeLeft The time left in the current game session in second.
 * @property currentQuestionIndex The current question index.
 * @property correctAnswerCount The number of correct answers in the current game session.
 * @property isXpDoublerActive `true` if xp doubler is active for current session, `false` otherwise.
 * if xp doubler duration end when this session is running, the effect will remain active for this session and reset when the session is stopped.
 */
@Parcelize
@Immutable
data class GameSessionState(
	val timeLeft: Int = 0,
	val currentQuestionIndex: Int = 0,
	val correctAnswerCount: Int = 0,
	val isXpDoublerActive: Boolean = false
): Parcelable
