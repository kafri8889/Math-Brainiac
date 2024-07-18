package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.ProtoUserPreference
import com.anafthdev.mathbrainiac.data.repository.UserPreferenceRepository
import com.anafthdev.mathbrainiac.model.UserPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferenceRepositoryImpl @Inject constructor(
    private val mbPreferenceDataSource: MbPreferenceDataSource
): UserPreferenceRepository {

    override val userPreference: Flow<UserPreference>
        get() = mbPreferenceDataSource.userPreference.map {
            UserPreference(it.xp, it.coins)
        }

    override suspend fun setXp(xp: (UserPreference) -> Long) {
        mbPreferenceDataSource.setXp { xp(it.toUserPreference()) }
    }

    override suspend fun setCoins(coins: (UserPreference) -> Int) {
        mbPreferenceDataSource.setCoins { coins(it.toUserPreference()) }
    }
}

private fun ProtoUserPreference.toUserPreference() = UserPreference(
    xp = xp,
    coins = coins
)
