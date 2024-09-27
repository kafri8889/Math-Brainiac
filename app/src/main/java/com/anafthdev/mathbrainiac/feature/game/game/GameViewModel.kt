package com.anafthdev.mathbrainiac.feature.game.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.GamePad
import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.Timer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

@HiltViewModel
class GameViewModel @Inject constructor(
	private val settingPreferenceRepository: SettingPreferenceRepository,
	private val powerUpPreferenceRepository: PowerUpPreferenceRepository,
	savedStateHandle: SavedStateHandle
): BaseViewModel<GameState>(
	savedStateHandle = savedStateHandle,
	defaultState = GameState()
) {

	private var onCountDownTimerFinished: () -> Unit = {}

	/**
	 * Count down timer before game start
	 */
	private val countDownTimer = Timer(viewModelScope).apply {
		countDown(INTERVAL_BEFORE_GAME_START_IN_SECOND.seconds, 1.seconds)

		setTimeListener(object : Timer.TimeListener {
			override fun onTick(time: Duration) {
				updateState {
					copy(
						gameCountDownTimer = time.inWholeSeconds.toInt()
					)
				}
			}

			override fun onFinish() {
				updateState {
					copy(
						gameCountDownTimer = 0
					)
				}

				onCountDownTimerFinished()
			}
		})
	}

	init {
		viewModelScope.launch {
			settingPreferenceRepository.settingPreference.collectLatest {
				updateState {
					copy(
						vibrationEnabled = it.vibrationEnabled
					)
				}
			}
		}

		viewModelScope.launch {
			powerUpPreferenceRepository.powerUpPreference.collectLatest { pref ->
				updateState {
					copy(
						powerUpPreference = pref
					)
				}
			}
		}
	}

	fun disableAnswerPad() {
		updateState {
			copy(
				canAnswer = false
			)
		}
	}

	fun enableAnswerPad() {
		updateState {
			copy(
				canAnswer = true
			)
		}
	}

	fun useExtraLife() {
		viewModelScope.launch {
			powerUpPreferenceRepository.setPowerUpPreference {
				it.copy(
					ownedExtraLife = it.ownedExtraLife - 1
				)
			}
		}
	}

	fun startCountDownTimer(onFinished: () -> Unit) {
		countDownTimer.start()
		onCountDownTimerFinished = onFinished
	}

	fun setGamePad(gamePad: GamePad) {
		updateState {
			copy(
				gamePad = gamePad
			)
		}
	}

	companion object {
		const val INTERVAL_BEFORE_GAME_START_IN_SECOND = 3
	}

}
