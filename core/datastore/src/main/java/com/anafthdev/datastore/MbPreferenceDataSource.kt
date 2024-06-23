package com.anafthdev.datastore

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MbPreferenceDataSource @Inject constructor(
    private val userPreferenceDataStore: DataStore<ProtoUserPreference>,
    private val userCredentialDataStore: DataStore<ProtoUserCredential>
) {

    val userPreference: Flow<ProtoUserPreference> = userPreferenceDataStore.data
    val userCredential: Flow<ProtoUserCredential> = userCredentialDataStore.data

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

}