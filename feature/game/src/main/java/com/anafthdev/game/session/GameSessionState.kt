package com.anafthdev.game.session

/**
 * @property timeLeft The time left in the current game session in second.
 * @property maxTime The maximum time allowed in the current game session in second.
 * @property currentQuestion The current question number.
 * @property questionCount The total number of questions in the current game session.
 */
data class GameSessionState(
	val timeLeft: Int = 0,
	val maxTime: Int = 0,
	val currentQuestion: Int = 0,
	val questionCount: Int = 0
)
