package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MbPreferenceDataSource @Inject constructor(
    private val userPreferenceDataStore: DataStore<ProtoUserPreference>,
    private val userCredentialDataStore: DataStore<ProtoUserCredential>,
    private val settingPreferenceDataStore: DataStore<ProtoSettingPreference>,
    private val highScoreDataStore: DataStore<ProtoHighScore>,
) {

    val userPreference: Flow<ProtoUserPreference> = userPreferenceDataStore.data
    val userCredential: Flow<ProtoUserCredential> = userCredentialDataStore.data
    val settingPreference: Flow<ProtoSettingPreference> = settingPreferenceDataStore.data
    val highScore: Flow<ProtoHighScore> = highScoreDataStore.data

    suspend fun setXp(xp: Long) {
        userPreferenceDataStore.updateData {
            it.copy(
                xp = xp
            )
        }
    }

    suspend fun setCoins(coins: Int) {
        userPreferenceDataStore.updateData {
            it.copy(
                coins = coins
            )
        }
    }

    suspend fun setUsername(username: String) {
        userCredentialDataStore.updateData {
            it.copy(
                username = username
            )
        }
    }

    suspend fun setProfileUrl(url: String) {
        userCredentialDataStore.updateData {
            it.copy(
                profileUrl = url
            )
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                soundEnabled = enabled
            )
        }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                vibrationEnabled = enabled
            )
        }
    }

    suspend fun setUseSystemFontEnabled(enabled: Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                useSystemFontEnabled = enabled
            )
        }
    }

    suspend fun setGameInputMethod(inputMethod: com.anafthdev.mathbrainiac.foundation.common.GameInputMethod) {
        settingPreferenceDataStore.updateData {
            it.copy(
                gameInputMethod = inputMethod.ordinal
            )
        }
    }

    suspend fun setFractionSimplificationHighScore(score: Int) {
        highScoreDataStore.updateData {
            it.copy(
                fractionSimplification = score
            )
        }
    }

    suspend fun setBalancedEquationsHighScore(score: Int) {
        highScoreDataStore.updateData {
            it.copy(
                balancedEquations = score
            )
        }
    }

    suspend fun setSequencePatternsHighScore(score: Int) {
        highScoreDataStore.updateData {
            it.copy(
                sequencePatterns = score
            )
        }
    }

    suspend fun setRapidCalculationsHighScore(score: Int) {
        highScoreDataStore.updateData {
            it.copy(
                rapidCalculations = score
            )
        }
    }

    suspend fun setTrigonometryHighScore(score: Int) {
        highScoreDataStore.updateData {
            it.copy(
                trigonometry = score
            )
        }
    }

}
