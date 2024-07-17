package com.anafthdev.mathbrainiac.feature.game.session

import com.anafthdev.mathbrainiac.foundation.common.QuestionGenerator
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

class GameSession(
	private val scope: CoroutineScope
) {

	// TODO: Migrate to explicit backing field feature in kotlin 2.0.0
	private val _gameSessionState = MutableStateFlow(GameSessionState())
	val gameSessionState: StateFlow<GameSessionState> = _gameSessionState

	private val _answerRecords = mutableListOf<AnswerRecord>()
	val answerRecords: List<AnswerRecord> = _answerRecords

	private val questionGenerator = QuestionGenerator()
	private val timer: com.anafthdev.mathbrainiac.foundation.common.Timer = com.anafthdev.mathbrainiac.foundation.common.Timer()
        .apply {
		setTimeListener(object : com.anafthdev.mathbrainiac.foundation.common.Timer.TimeListener {
			override fun onTick(time: Duration) {
				sessionListener?.onTimeChanged(time)

				Timber.d("millisUntilFinished: ${time.inWholeMilliseconds}")

				scope.launch {
					_gameSessionState.emit(
						gameSessionState.value.copy(
							timeLeft = time.inWholeSeconds.toInt()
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
		})
	}

	private var sessionListener: SessionListener? = null

	var isSessionRunning: Boolean = false
		private set

	/**
	 * Start the game session.
	 */
	suspend fun start(
        gameDifficulty: com.anafthdev.mathbrainiac.foundation.common.GameDifficulty,
        gameCategory: com.anafthdev.mathbrainiac.foundation.common.GameCategory
	) {
		isSessionRunning = true

		val questions = questionGenerator.generate(gameDifficulty, gameCategory)

		timer.countDown(gameDifficulty.timePerQuestion.seconds, 1.seconds)

		_gameSessionState.emit(
			gameSessionState.value.copy(
				questions = questions,
				currentQuestion = questions[0],
				maxTime = gameDifficulty.timePerQuestion,
				timeLeft = gameDifficulty.timePerQuestion
			).also { Timber.d("session started: $it") }
		)
	}

	/**
	 * Stop the game session.
	 */
	fun stop() {
		isSessionRunning = false
		timer.stop()
		_answerRecords.clear()
		_gameSessionState.value = GameSessionState()
	}

	fun recordAnswer(answer: String) {
		gameSessionState.value.currentQuestion?.let { question ->
			Timber.d("Is answer correct (questionId: ${question.id})? ${answer == question.correctAnswer}")

			val answerRecord = AnswerRecord(
				id = Random.nextInt(),
				questionId = question.id,
				answer = answer,
				timeLeft = gameSessionState.value.timeLeft
			)

			if (!_answerRecords.any { it.questionId == answerRecord.questionId }) {
				sessionListener?.onQuestionAnswered(question, answerRecord)
				_answerRecords.add(answerRecord)

				nextQuestion()
			}
		}
	}

	fun setSessionListener(sessionListener: SessionListener) {
		this.sessionListener = sessionListener
	}

	fun startTimer() {
		timer.start()
	}

	fun stopTimer() {
		timer.stop()
	}

	fun pauseTimer() {
		timer.pause()
	}

	fun resumeTimer() {
		timer.resume()
	}

	fun nextQuestion() {
		stopTimer()

		timer.reset()
		timer.countDown(gameSessionState.value.maxTime.seconds, 1.seconds)

		scope.launch {
			val state = gameSessionState.value

			if (state.currentQuestionIndex + 1 >= state.questions.size) {
				sessionListener?.onGameFinished()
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
		 * Called when the current question is answered
		 */
		fun onQuestionAnswered(question: Question, answer: AnswerRecord)

		/**
		 * Called when the time changed
		 */
		fun onTimeChanged(timeLeft: Duration)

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
