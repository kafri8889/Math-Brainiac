package com.anafthdev.mathbrainiac.feature.shop

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.anafthdev.mathbrainiac.data.PowerUp
import com.anafthdev.mathbrainiac.data.PowerUpPack
import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.UserPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.base.BaseViewModel
import com.anafthdev.mathbrainiac.foundation.common.Timer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val userPreferenceRepository: UserPreferenceRepository,
    private val powerUpPreferenceRepository: PowerUpPreferenceRepository,
    savedStateHandle: SavedStateHandle
): BaseViewModel<ShopState>(
    savedStateHandle = savedStateHandle,
    defaultState = ShopState()
) {

    // TODO: pindah timer sama pengecekan power up ad free sama doubler ke application level.
    //  Soalnya kalo ga gitu nanti pas waktunya habis efeknya bakal masih ada, baru ilang kalo
    //  user ke shop screen.

    private val timerAdFree = Timer().apply {
        setTimeListener(object : Timer.TimeListener {
            override fun onTick(time: Duration) {
                updateState {
                    copy(
                        adFreeTimeLeft = time
                    )
                }
            }

            override fun onFinish() {
                viewModelScope.launch {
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
    }

    private val timerXpDoubler = Timer().apply {
        setTimeListener(object : Timer.TimeListener {
            override fun onTick(time: Duration) {
                updateState {
                    copy(
                        xpDoublerTimeLeft = time
                    )
                }
            }

            override fun onFinish() {
                viewModelScope.launch {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            xpDoublerFrom = 0,
                            xpDoublerUntil = 0
                        )
                    }
                }
            }
        })
    }

    init {
        viewModelScope.launch {
            userPreferenceRepository.setCoins { 32322 }
            userPreferenceRepository.userPreference.combine(
                powerUpPreferenceRepository.powerUpPreference
            ) { userPreference, ownedPowerUp ->
                userPreference to ownedPowerUp
            }.collectLatest { (userPreference, powerUpPreference) ->
                if (powerUpPreference.isAdFree && !timerAdFree.isRunning()) {
                    timerAdFree.countDown(
                        interval = 1.seconds,
                        future = powerUpPreference.adFreeUntil
                            .minus(System.currentTimeMillis())
                            .coerceAtLeast(0)
                            .milliseconds
                    )
                }

                if (powerUpPreference.isXpDoublerActive && !timerXpDoubler.isRunning()) {
                    timerXpDoubler.countDown(
                        interval = 1.seconds,
                        future = powerUpPreference.xpDoublerUntil
                            .minus(System.currentTimeMillis())
                            .coerceAtLeast(0)
                            .milliseconds
                    )
                }

                if (System.currentTimeMillis() >= powerUpPreference.adFreeUntil) {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            ownedAdFreeTime = 0,
                            adFreeFrom = 0,
                            adFreeUntil = 0
                        )
                    }
                }

                if (System.currentTimeMillis() >= powerUpPreference.xpDoublerUntil) {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            xpDoublerFrom = 0,
                            xpDoublerUntil = 0
                        )
                    }
                }

//                timer.countDown(
//                    interval = 1.seconds,
//                    future = System.currentTimeMillis().milliseconds.plus(60.seconds).inWholeMilliseconds
//                        .minus(System.currentTimeMillis())
//                        .coerceAtLeast(0)
//                        .milliseconds
//                )

                updateState {
                    copy(
                        coins = userPreference.coins,
                        adFreeTimeLeft = timerAdFree.getElapsedTime(),
                        xpDoublerTimeLeft = timerXpDoubler.getElapsedTime(),
                        powerUpPreference = powerUpPreference,
                        // TODO: Remote config discount
                        singlePowerUpPackDiscount = PowerUpPack.Single.defaultDiscount,
                        mediumPowerUpPackDiscount = PowerUpPack.Medium.defaultDiscount,
                        largePowerUpPackDiscount = PowerUpPack.Large.defaultDiscount
                    )
                }

                if (!timerAdFree.isRunning() && powerUpPreference.isAdFree) timerAdFree.start()
                if (!timerXpDoubler.isRunning() && powerUpPreference.isXpDoublerActive) timerXpDoubler.start()

//                updateState {
//                    copy(
//                        coins = userPreference.coins,
//                        powerUpPreference = powerUpPreference.copy(
//                            ownedAdFreeTime = 1,
//                            adFreeUntil = System.currentTimeMillis().milliseconds.plus(60.seconds).inWholeMilliseconds,
//                            adFreeFrom = System.currentTimeMillis(),
//                        )
//                    )
//                }
            }
        }
    }

    /**
     * Return power up discount in percent
     */
    private fun getPowerUpDiscount(pack: PowerUpPack): Int {
        return when (pack) {
            PowerUpPack.Single -> state.value.singlePowerUpPackDiscount
            PowerUpPack.Medium -> state.value.mediumPowerUpPackDiscount
            PowerUpPack.Large -> state.value.largePowerUpPackDiscount
        }
    }

    fun canBuyPowerUp(powerUp: PowerUp, pack: PowerUpPack): Boolean {
        return state.value.coins >= pack.calculatePrice(powerUp.defaultPrice, getPowerUpDiscount(pack))
    }

    fun buyPowerUp(powerUp: PowerUp, pack: PowerUpPack) {
        viewModelScope.launch {
            userPreferenceRepository.setCoins {
                it.coins - pack.calculatePrice(powerUp.defaultPrice, getPowerUpDiscount(pack))
            }

            powerUpPreferenceRepository.setPowerUpPreference {
                when (powerUp) {
                    PowerUp.AdFreeTime -> it.copy(
                        ownedAdFreeTime = pack.amount,
                        adFreeFrom = System.currentTimeMillis(),
                        adFreeUntil = System.currentTimeMillis().milliseconds.plus(1.days).inWholeMilliseconds,
                    )
                    PowerUp.XpDoubler -> it.copy(ownedXpDoubler = it.ownedXpDoubler + pack.amount)
                    PowerUp.ExtraLife -> it.copy(ownedExtraLife = it.ownedExtraLife + pack.amount)
                    PowerUp.TimeFreeze -> it.copy(ownedTimeFreeze = it.ownedTimeFreeze + pack.amount)
                }
            }
        }
    }

    /**
     * Activate power up like xp doubler
     */
    fun activatePowerUp(powerUp: PowerUp) {
        viewModelScope.launch {
            when (powerUp) {
                PowerUp.XpDoubler -> {
                    powerUpPreferenceRepository.setPowerUpPreference {
                        it.copy(
                            ownedXpDoubler = it.ownedXpDoubler - 1,
                            xpDoublerFrom = System.currentTimeMillis(),
                            xpDoublerUntil = System.currentTimeMillis().milliseconds.plus(15.minutes).inWholeMilliseconds,
                        )
                    }
                }
                else -> {}
            }
        }
    }

    companion object {
        /**
         * Get fraction for countdown indicator
         */
        fun getFraction(startTime: Long, currentTime: Long, expireTime: Long): Float {
            val totalDuration = (expireTime - startTime).toDuration(DurationUnit.MILLISECONDS)
            val elapsedDuration = (currentTime - startTime).toDuration(DurationUnit.MILLISECONDS)
            return (elapsedDuration / totalDuration).toFloat()
        }
    }
}
