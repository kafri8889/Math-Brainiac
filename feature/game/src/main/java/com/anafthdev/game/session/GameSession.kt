package com.anafthdev.game.session

import android.os.CountDownTimer
import com.anafthdev.common.GameCategory
import com.anafthdev.common.GameDifficulty
import com.anafthdev.game.common.QuestionGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class GameSession(
	private val scope: CoroutineScope
) {

	// TODO: Migrate to explicit backing field feature in kotlin 2.0.0
	private val _gameSessionState = MutableStateFlow(GameSessionState())
	val gameSessionState: StateFlow<GameSessionState> = _gameSessionState

	private val questionGenerator = QuestionGenerator()

	private var countDownTimer: CountDownTimer? = null
	private var sessionListener: SessionListener? = null

	private fun getCountDownTimer(
		timeInSeconds: Int
	): CountDownTimer {
		return object : CountDownTimer(timeInSeconds.toLong() * 1000, 1000) {
			override fun onTick(millisUntilFinished: Long) {
				sessionListener?.onTimeChanged(millisUntilFinished)

				Timber.d("millisUntilFinished: $millisUntilFinished")

				scope.launch {
					_gameSessionState.emit(
						gameSessionState.value.copy(
							timeLeft = millisUntilFinished.toInt() / 1000
						).also { Timber.d("timeLeft: ${it.timeLeft}") }
					)
				}
			}

			override fun onFinish() {
				if (gameSessionState.value.currentQuestionIndex + 1 >= gameSessionState.value.questions.size) {
					sessionListener?.onGameFinished()
				}

				sessionListener?.onTimeFinished()
			}
		}
	}

	/**
	 * Start the game session.
	 */
	fun start(
		gameDifficulty: GameDifficulty,
		gameCategory: GameCategory
	) {
		val questions = questionGenerator.generate(gameDifficulty, gameCategory)

		countDownTimer = getCountDownTimer(gameDifficulty.timePerQuestion)

		scope.launch {
			_gameSessionState.emit(
				gameSessionState.value.copy(
					questions = questions,
					currentQuestion = questions[0],
					maxTime = gameDifficulty.timePerQuestion,
					timeLeft = gameDifficulty.timePerQuestion
				).also { Timber.d("session started: $it") }
			)

		}
	}

	fun setSessionListener(sessionListener: SessionListener) {
		this.sessionListener = sessionListener
	}

	fun startTimer() {
		countDownTimer?.start()
	}

	fun stopTimer() {
		countDownTimer?.cancel()
	}

	fun nextQuestion() {
		stopTimer()
		countDownTimer = getCountDownTimer(gameSessionState.value.maxTime)

		scope.launch {
			val state = gameSessionState.value

			if (state.currentQuestionIndex + 1 >= state.questions.size) {
				return@launch
			}

			_gameSessionState.emit(
				state.copy(
					currentQuestionIndex = state.currentQuestionIndex + 1,
					currentQuestion = state.questions[state.currentQuestionIndex + 1],
					timeLeft = state.maxTime
				)
			)

			startTimer()
		}
	}

	interface SessionListener {

		/**
		 * Called when the time changed every 1 second
		 */
		fun onTimeChanged(timeLeftInMillis: Long)

		/**
		 * Called when time for current question is finished
		 */
		fun onTimeFinished()

		/**
		 * Called when the game is finished (all question answered)
		 */
		fun onGameFinished()
	}

}
