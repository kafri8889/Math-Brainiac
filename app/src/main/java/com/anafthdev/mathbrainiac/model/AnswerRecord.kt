package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * Class used to store user answer history
 *
 * @property id The unique identifier of the answer record
 * @property questionId The unique identifier of the question [Question.id]
 * @property answer The user's answer as LaTeX string, one of [Question.answers]
 * @property timeLeft The time left in the current game session
 */
@Parcelize
@Serializable
data class AnswerRecord(
	val id: Int,
	val questionId: Int,
	val answer: String,
	val timeLeft: Int
): Parcelable
