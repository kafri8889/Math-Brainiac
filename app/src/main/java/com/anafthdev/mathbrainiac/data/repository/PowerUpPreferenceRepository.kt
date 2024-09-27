package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.PowerUpPreference
import kotlinx.coroutines.flow.Flow

interface PowerUpPreferenceRepository {

    val powerUpPreference: Flow<PowerUpPreference>

    suspend fun setPowerUpPreference(powerUpPreference: (PowerUpPreference) -> PowerUpPreference)
}
