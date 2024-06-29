package com.anafthdev.game.data

import com.anafthdev.game.model.Answer

object LocalAnswerDataProvider {

	object TrueOrFalse {
		val answer1 = Answer(
			questionId = 1,
			answer = "false"
		)

		val answer2 = Answer(
			questionId = 2,
			answer = "true"
		)

		val answer3 = Answer(
			questionId = 3,
			answer = "true"
		)
	}

}
