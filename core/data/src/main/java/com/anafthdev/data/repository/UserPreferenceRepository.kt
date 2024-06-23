package com.anafthdev.data.repository

import com.anafthdev.model.UserPreference
import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {

    val userPreference: Flow<UserPreference>

    suspend fun setXp(xp: Long)
    suspend fun setCoins(coins: Int)

}