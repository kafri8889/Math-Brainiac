package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Immutable
@Serializable
data class Question(
	val id: Int,
	/**
	 * The question as LaTeX string
	 */
	val question: String,
	/**
	 * The answered question as LaTeX string. e.g:
	 *
	 * if the question is `1 + 1 = ?` and [correctAnswer] is `2`, then the answered question is `1 + 1 = 2`
	 */
	@Deprecated(message = "maybe not used")
	val answeredQuestion: String,
	/**
	 * The correct answer as LaTeX string
	 */
	val correctAnswer: String,
	/**
	 * The list of answers as LaTeX string, include the correct answer.
	 */
	val answers: List<String>
): Parcelable
