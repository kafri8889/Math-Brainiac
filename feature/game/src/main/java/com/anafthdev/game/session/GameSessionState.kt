package com.anafthdev.game.session

import com.anafthdev.game.model.Question

/**
 * @property timeLeft The time left in the current game session in second.
 * @property maxTime The maximum time allowed in the current game session in second.
 * @property currentQuestionIndex The current question index.
 */
data class GameSessionState(
	val timeLeft: Int = 0,
	val maxTime: Int = 0,
	val questions: List<Question> = emptyList(),
	val currentQuestion: Question? = null,
	val currentQuestionIndex: Int = 0
)
