package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class AdFreeTimer @Inject constructor(
    private val powerUpPreferenceRepository: PowerUpPreferenceRepository
): Timer() {
    private var _onTick: (Duration) -> Unit = {}

    init {
        setTimeListener(object : TimeListener {
            override fun onTick(time: Duration) {
                _onTick(time)
            }

            override fun onFinish() {
                reset()
                scope.launch {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            ownedAdFreeTime = 0,
                            adFreeFrom = 0,
                            adFreeUntil = 0
                        )
                    }
                }
            }
        })

        scope.launch {
            powerUpPreferenceRepository.powerUpPreference.collectLatest { pref ->
                if (pref.isAdFree && !isRunning()) {
                    countDown(
                        interval = 1.seconds,
                        future = pref.adFreeUntil
                            .minus(System.currentTimeMillis())
                            .coerceAtLeast(0)
                            .milliseconds
                    )

                    start()
                }
            }
        }
    }

    fun setOnTickListener(onTick: (Duration) -> Unit) {
        _onTick = onTick
    }
}

class XpDoublerTimer @Inject constructor(
    private val powerUpPreferenceRepository: PowerUpPreferenceRepository
): Timer() {
    private var _onTick: (Duration) -> Unit = {}

    init {
        setTimeListener(object : TimeListener {
            override fun onTick(time: Duration) {
                _onTick(time)
            }

            override fun onFinish() {
                reset()
                scope.launch {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            xpDoublerFrom = 0,
                            xpDoublerUntil = 0
                        )
                    }
                }
            }
        })

        scope.launch {
            powerUpPreferenceRepository.powerUpPreference.collectLatest { pref ->
                if (pref.isXpDoublerActive && !isRunning()) {
                    countDown(
                        interval = 1.seconds,
                        future = pref.xpDoublerUntil
                            .minus(System.currentTimeMillis())
                            .coerceAtLeast(0)
                            .milliseconds
                    )

                    start()
                }
            }
        }
    }

    fun setOnTickListener(onTick: (Duration) -> Unit) {
        _onTick = onTick
    }
}
