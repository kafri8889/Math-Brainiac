package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.ProtoPowerUpPreference
import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.model.PowerUpPreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PowerUpPreferenceRepositoryImpl @Inject constructor(
    private val mbPreferenceDataSource: MbPreferenceDataSource
): PowerUpPreferenceRepository {

    override val powerUpPreference: Flow<PowerUpPreference>
        get() = mbPreferenceDataSource.ownedPowerUp.map {
            PowerUpPreference(
                ownedAdFreeTime = it.ownedAdFreeTime,
                ownedXpDoubler = it.ownedXpDoubler,
                ownedExtraLife = it.ownedExtraLife,
                ownedTimeFreeze = it.ownedTimeFreeze,
                adFreeUntil = it.adFreeUntil,
                adFreeFrom = it.adFreeFrom,
                xpDoublerFrom = it.xpDoublerFrom,
                xpDoublerUntil = it.xpDoublerUntil
            )
        }

    override suspend fun setPowerUpPreference(powerUpPreference: (PowerUpPreference) -> PowerUpPreference) {
        mbPreferenceDataSource.setPowerUpPreference { powerUpPreference(it.toPowerUpPreference()).toProtoPowerUpPreference() }
    }
}

private fun ProtoPowerUpPreference.toPowerUpPreference(): PowerUpPreference {
    return PowerUpPreference(
        ownedAdFreeTime = ownedAdFreeTime,
        ownedXpDoubler = ownedXpDoubler,
        ownedExtraLife = ownedExtraLife,
        ownedTimeFreeze = ownedTimeFreeze,
        adFreeUntil = adFreeUntil,
        adFreeFrom = adFreeFrom,
        xpDoublerFrom = xpDoublerFrom,
        xpDoublerUntil = xpDoublerUntil
    )
}

private fun PowerUpPreference.toProtoPowerUpPreference(): ProtoPowerUpPreference {
    return ProtoPowerUpPreference(
        ownedAdFreeTime = ownedAdFreeTime,
        ownedXpDoubler = ownedXpDoubler,
        ownedExtraLife = ownedExtraLife,
        ownedTimeFreeze = ownedTimeFreeze,
        adFreeUntil = adFreeUntil,
        adFreeFrom = adFreeFrom,
        xpDoublerFrom = xpDoublerFrom,
        xpDoublerUntil = xpDoublerUntil
    )
}
