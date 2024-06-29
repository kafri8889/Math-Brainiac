package com.anafthdev.game.model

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
)
