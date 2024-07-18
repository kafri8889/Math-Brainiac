package com.anafthdev.mathbrainiac.feature.game

import android.os.CountDownTimer
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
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
import kotlin.math.max
import kotlin.time.Duration

@HiltViewModel
class GameViewModel @Inject constructor(
	private val mbPreferenceDataSource: MbPreferenceDataSource,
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
						var isNewHighScore = false

						// Save XP, Coin and Score
						mbPreferenceDataSource.run {
							setCoins { it.coins + state.value.correctAnswerCount }
							setXp { it.xp + state.value.xp }

							when (state.value.gameCategory) {
								GameCategory.FractionSimplification -> setFractionSimplificationHighScore {
									isNewHighScore = state.value.score > it.fractionSimplification
									max(it.fractionSimplification, state.value.score)
								}
								GameCategory.BalancedEquations -> setBalancedEquationsHighScore {
									isNewHighScore = state.value.score > it.balancedEquations
									max(it.balancedEquations, state.value.score)
								}
								GameCategory.SequencePatterns -> setSequencePatternsHighScore {
									isNewHighScore = state.value.score > it.sequencePatterns
									max(it.sequencePatterns, state.value.score)
								}
								GameCategory.RapidCalculations -> setRapidCalculationsHighScore {
									isNewHighScore = state.value.score > it.rapidCalculations
									max(it.rapidCalculations, state.value.score)
								}
								GameCategory.TrueOrFalse -> setTrueOrFalseHighScore {
									isNewHighScore = state.value.score > it.trueOrFalse
									max(it.trueOrFalse, state.value.score)
								}
								GameCategory.Trigonometry -> setTrigonometryHighScore {
									isNewHighScore = state.value.score > it.trigonometry
									max(it.trigonometry, state.value.score)
								}
								else -> {}
							}
						}

						sendEvent(GameEvent.GameFinished(isNewHighScore))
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
