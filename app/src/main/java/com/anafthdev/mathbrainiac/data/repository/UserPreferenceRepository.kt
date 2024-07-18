package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.UserPreference
import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {

    val userPreference: Flow<UserPreference>

    suspend fun setXp(xp: (UserPreference) -> Long)

    suspend fun setCoins(coins: (UserPreference) -> Int)

}
