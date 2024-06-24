package com.anafthdev.datastore

import androidx.datastore.core.DataStore
import com.anafthdev.common.GameInputMethod
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MbPreferenceDataSource @Inject constructor(
    private val userPreferenceDataStore: DataStore<ProtoUserPreference>,
    private val userCredentialDataStore: DataStore<ProtoUserCredential>,
    private val settingPreferenceDataStore: DataStore<ProtoSettingPreference>
) {

    val userPreference: Flow<ProtoUserPreference> = userPreferenceDataStore.data
    val userCredential: Flow<ProtoUserCredential> = userCredentialDataStore.data
    val settingPreference: Flow<ProtoSettingPreference> = settingPreferenceDataStore.data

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

    suspend fun setGameInputMethod(inputMethod: GameInputMethod) {
        settingPreferenceDataStore.updateData {
            it.copy(
                gameInputMethod = inputMethod.ordinal
            )
        }
    }

}
