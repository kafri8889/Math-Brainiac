package com.anafthdev.mathbrainiac.data.datastore

import androidx.datastore.core.DataStore
import com.anafthdev.mathbrainiac.data.DivisionStyle
import com.anafthdev.mathbrainiac.data.Language
import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.data.ModuloStyle
import com.anafthdev.mathbrainiac.data.MultiplicationStyle
import com.anafthdev.mathbrainiac.foundation.common.GameInputMethod
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MbPreferenceDataSource @Inject constructor(
    private val userPreferenceDataStore: DataStore<ProtoUserPreference>,
    private val userCredentialDataStore: DataStore<ProtoUserCredential>,
    private val settingPreferenceDataStore: DataStore<ProtoSettingPreference>,
    private val highScoreDataStore: DataStore<ProtoHighScore>,
    private val ownedPowerUpDataStore: DataStore<ProtoPowerUpPreference>
) {

    val userPreference: Flow<ProtoUserPreference> = userPreferenceDataStore.data
    val userCredential: Flow<ProtoUserCredential> = userCredentialDataStore.data
    val settingPreference: Flow<ProtoSettingPreference> = settingPreferenceDataStore.data
    val highScore: Flow<ProtoHighScore> = highScoreDataStore.data
    val ownedPowerUp: Flow<ProtoPowerUpPreference> = ownedPowerUpDataStore.data

    suspend fun setXp(xp: (ProtoUserPreference) -> Long) {
        userPreferenceDataStore.updateData {
            it.copy(
                xp = xp(it)
            )
        }
    }

    suspend fun setCoins(coins: (ProtoUserPreference) -> Int) {
        userPreferenceDataStore.updateData {
            it.copy(
                coins = coins(it)
            )
        }
    }

    suspend fun setUsername(username: (ProtoUserCredential) -> String) {
        userCredentialDataStore.updateData {
            it.copy(
                username = username(it)
            )
        }
    }

    suspend fun setProfileUrl(url: (ProtoUserCredential) -> String) {
        userCredentialDataStore.updateData {
            it.copy(
                profileUrl = url(it)
            )
        }
    }

    suspend fun setSoundEnabled(enabled: (ProtoSettingPreference) -> Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                soundEnabled = enabled(it)
            )
        }
    }

    suspend fun setVibrationEnabled(enabled: (ProtoSettingPreference) -> Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                vibrationEnabled = enabled(it)
            )
        }
    }

    suspend fun setUseSystemFontEnabled(enabled: (ProtoSettingPreference) -> Boolean) {
        settingPreferenceDataStore.updateData {
            it.copy(
                useSystemFontEnabled = enabled(it)
            )
        }
    }

    suspend fun setGameInputMethod(inputMethod: (ProtoSettingPreference) -> GameInputMethod) {
        settingPreferenceDataStore.updateData {
            it.copy(
                gameInputMethod = inputMethod(it).ordinal
            )
        }
    }

    suspend fun setLanguage(language: (ProtoSettingPreference) -> Language) {
        settingPreferenceDataStore.updateData {
            it.copy(
                language = language(it).ordinal
            )
        }
    }

    suspend fun setFractionSimplificationHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                fractionSimplification = score(it)
            )
        }
    }

    suspend fun setBalancedEquationsHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                balancedEquations = score(it)
            )
        }
    }

    suspend fun setSequencePatternsHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                sequencePatterns = score(it)
            )
        }
    }

    suspend fun setRapidCalculationsHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                rapidCalculations = score(it)
            )
        }
    }

//    suspend fun setTrigonometryHighScore(score: (ProtoHighScore) -> Int) {
//        highScoreDataStore.updateData {
//            it.copy(
//                trigonometry = score(it)
//            )
//        }
//    }

    suspend fun setTrueOrFalseHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                trueOrFalse = score(it)
            )
        }
    }

    suspend fun setModuloArithmeticHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                moduloArithmetic = score(it)
            )
        }
    }

    suspend fun setMatrixHighScore(score: (ProtoHighScore) -> Int) {
        highScoreDataStore.updateData {
            it.copy(
                matrix = score(it)
            )
        }
    }

    suspend fun setMultiplicationStyle(style: (ProtoSettingPreference) -> MultiplicationStyle) {
        settingPreferenceDataStore.updateData {
            it.copy(
                styleMultiplication = style(it).ordinal
            )
        }
    }

    suspend fun setDivisionStyle(style: (ProtoSettingPreference) -> DivisionStyle) {
        settingPreferenceDataStore.updateData {
            it.copy(
                styleDivision = style(it).ordinal
            )
        }
    }

    suspend fun setModuloStyle(style: (ProtoSettingPreference) -> ModuloStyle) {
        settingPreferenceDataStore.updateData {
            it.copy(
                styleModulo = style(it).ordinal
            )
        }
    }

    suspend fun setMatrixStyle(style: (ProtoSettingPreference) -> MatrixStyle) {
        settingPreferenceDataStore.updateData {
            it.copy(
                styleMatrix = style(it).ordinal
            )
        }
    }

    suspend fun setPowerUpPreference(powerUp: (ProtoPowerUpPreference) -> ProtoPowerUpPreference) {
        ownedPowerUpDataStore.updateData {
            powerUp(it)
        }
    }

}
