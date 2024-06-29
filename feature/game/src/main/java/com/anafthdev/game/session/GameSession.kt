package com.anafthdev.game.session

import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.game.common.QuestionGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class GameSession {

	// TODO: Migrate to explicit backing field feature in kotlin 2.0.0
	private val _gameSessionState = MutableStateFlow(GameSessionState())
	val gameSessionState: StateFlow<GameSessionState> = _gameSessionState

	private val questionGenerator = QuestionGenerator()

	/**
	 * Start the game session.
	 */
	suspend fun start(
		gameDifficulty: GameDifficulty,
		gameCategory: GameCategory
	) {
		val questions = questionGenerator.generate(gameDifficulty, gameCategory)

		_gameSessionState.emit(
			gameSessionState.value.copy(
				questions = questions,
				currentQuestion = questions[0]
			)
		)
	}

	fun generate(
		gameDifficulty: GameDifficulty,
		gameCategory: GameCategory
	) {

	}

}
