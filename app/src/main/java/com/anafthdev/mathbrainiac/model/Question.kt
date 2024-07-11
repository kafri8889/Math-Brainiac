package com.anafthdev.mathbrainiac.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class Question(
	val id: Int,
	/**
	 * The question as LaTeX string
	 */
	val question: String,
	/**
	 * The correct answer as LaTeX string
	 */
	val correctAnswer: String,
	/**
	 * The list of answers as LaTeX string, include the correct answer.
	 */
	val answers: List<String>
): Parcelable
