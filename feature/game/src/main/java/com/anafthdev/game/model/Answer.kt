package com.anafthdev.game.model

/**
 * @param questionId The id of the question
 * @param answer The answer of the question as LaTeX string
 */
@Deprecated("Use answer property in Question class instead")
data class Answer(
	val questionId: Int,
	val answer: String
) {

	/**
	 * @return true if the answer is correct, false otherwise
	 */
	fun isCorrect(answer: String, ignoreCase: Boolean = true): Boolean = this.answer.equals(answer, ignoreCase)
}
