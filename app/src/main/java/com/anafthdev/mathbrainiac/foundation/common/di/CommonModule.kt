package com.anafthdev.mathbrainiac.foundation.common.di

import com.anafthdev.mathbrainiac.data.repository.PowerUpPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.common.AdFreeTimer
import com.anafthdev.mathbrainiac.foundation.common.LatexStyleManager
import com.anafthdev.mathbrainiac.foundation.common.XpDoublerTimer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class CommonModule {

    @Provides
    @Singleton
    fun provideLatexStyleManager(
        settingPreferenceRepository: SettingPreferenceRepository
    ): LatexStyleManager = LatexStyleManager(settingPreferenceRepository)

    @Provides
    @Singleton
    fun provideAdFreeTimer(
        powerUpPreferenceRepository: PowerUpPreferenceRepository
    ): AdFreeTimer = AdFreeTimer(powerUpPreferenceRepository)

    @Provides
    @Singleton
    fun provideXpDoublerTimer(
        powerUpPreferenceRepository: PowerUpPreferenceRepository
    ): XpDoublerTimer = XpDoublerTimer(powerUpPreferenceRepository)

}
