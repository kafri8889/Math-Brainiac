package com.anafthdev.mathbrainiac.foundation.common.di

import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.foundation.common.LatexStyleManager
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

}
