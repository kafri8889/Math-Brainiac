package com.anafthdev.mathbrainiac.data

import com.anafthdev.mathbrainiac.model.Question

object LocalQuestionDataProvider {

	object TrueOrFalse {
		val question1 = Question(
			id = 1,
			question = "x + 2 = x - 2",
			answeredQuestion = "",
			correctAnswer = "false",
			answers = listOf("true", "false")
		)

		val question2 = Question(
			id = 2,
			question = "\\frac{2}{6} = \\frac{1}{3}",
			answeredQuestion = "",
			correctAnswer = "true",
			answers = listOf("true", "false")
		)

		val question3 = Question(
			id = 3,
			question = "sin(60^\\circ) = \\frac{1}{2}\\sqrt{3}",
			answeredQuestion = "",
			correctAnswer = "true",
			answers = listOf("true", "false")
		)

		val values = listOf(
			question1,
			question2,
			question3
		)
	}

}
