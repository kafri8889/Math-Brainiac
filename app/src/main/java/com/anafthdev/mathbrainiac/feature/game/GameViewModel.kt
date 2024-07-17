package com.anafthdev.mathbrainiac.feature.game

import android.os.CountDownTimer
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.feature.game.session.GameSession
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.GameCategory
import com.anafthdev.mathbrainiac.foundation.common.GameDifficulty
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Duration

@HiltViewModel
class GameViewModel @Inject constructor(
	savedStateHandle: SavedStateHandle
): BaseViewModel<GameState>(
	savedStateHandle = savedStateHandle,
	defaultState = GameState()
) {

	private val argGameDifficulty = savedStateHandle.getStateFlow<GameDifficulty?>("gameDifficulty", null)
	private val argGameCategory = savedStateHandle.getStateFlow<GameCategory?>("gameCategory", null)

	private val gameSession = GameSession(viewModelScope)

	/**
	 * Count down timer before game start
	 */
	private val gameCountDownTimer = object : CountDownTimer(
		INTERVAL_BEFORE_GAME_START_IN_SECOND * 1000L + 1,
		1000
	) {
		override fun onTick(millisUntilFinished: Long) {
			updateState {
				copy(
					gameCountDownTimer = millisUntilFinished.toInt() / 1000
				)
			}
		}

		override fun onFinish() {
			updateState {
				copy(
					gameCountDownTimer = 0
				)
			}

			startTimer()
		}
	}

	val gameSessionState = gameSession.gameSessionState

	init {
		viewModelScope.launch {
			combine(
				argGameDifficulty.filterNotNull(),
				argGameCategory.filterNotNull()
			) { difficulty, category ->
				difficulty to category
			}.collect { (difficulty, category) ->
				if (!gameSession.isSessionRunning) {
					// Start session
					gameSession.start(
						gameDifficulty = difficulty,
						gameCategory = category
					)

					gameCountDownTimer.start()
				}

				updateState {
					copy(
						gameDifficulty = difficulty,
						gameCategory = category,
					)
				}
			}
		}

		gameSession.setSessionListener(
			object : GameSession.SessionListener {
				override fun onTimeChanged(timeLeft: Duration) {}

				override fun onQuestionAnswered(question: Question, answer: AnswerRecord) {
					updateState {
						copy(
							correctAnswerCount = correctAnswerCount + if (answer.answer == question.correctAnswer) 1 else 0,
							score = score + if (answer.answer == question.correctAnswer) {
								((gameDifficulty.baseXp + (answer.timeLeft * 10)) * gameDifficulty.scoreMultiplier).toInt()
							} else 0,
							xp = xp + if (answer.answer == question.correctAnswer) {
								gameDifficulty.baseXp + (answer.timeLeft * gameDifficulty.xpMultiplier)
							} else 0
						)
					}
				}

				override fun onTimeFinished() {
					recordAnswer("")
				}

				override fun onGameFinished() {
					Timber.d("Game finished")
					Timber.d("${gameSession.answerRecords}")

					viewModelScope.launch {
						sendEvent(GameEvent.GameFinished(gameSessionState.value.questions, gameSession.answerRecords))
					}
				}
			}
		)
	}

	fun recordAnswer(answer: String) = gameSession.recordAnswer(answer)

	fun startTimer() = gameSession.startTimer()

	fun pauseTimer() = gameSession.pauseTimer()

	fun resumeTimer() = gameSession.resumeTimer()

	companion object {
		const val INTERVAL_BEFORE_GAME_START_IN_SECOND = 3
	}

}
