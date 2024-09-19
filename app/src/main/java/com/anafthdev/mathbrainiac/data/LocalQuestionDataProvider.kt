package com.anafthdev.mathbrainiac.data

import com.anafthdev.mathbrainiac.model.Question

object LocalQuestionDataProvider {

	object TrueOrFalse {
		val question1 = Question(
			id = 1,
			question = "x + 2 = x - 2",
			correctAnswer = "false",
			answers = listOf("true", "false"),
			sessionId = 0,
			index = 0
		)

		val question2 = Question(
			id = 2,
			question = "\\frac{2}{6} = \\frac{1}{3}",
			correctAnswer = "true",
			answers = listOf("true", "false"),
			sessionId = 0,
			index = 1
		)

		val question3 = Question(
			id = 3,
			question = "sin(60^\\circ) = \\frac{1}{2}\\sqrt{3}",
			correctAnswer = "true",
			answers = listOf("true", "false"),
			sessionId = 0,
			index = 2
		)

		val values = listOf(
			question1,
			question2,
			question3
		)
	}

}
