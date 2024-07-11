package com.anafthdev.mathbrainiac.data.di

import com.anafthdev.mathbrainiac.data.repository.HighScoreRepository
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.UserCredentialRepository
import com.anafthdev.mathbrainiac.data.repository.UserPreferenceRepository
import com.anafthdev.mathbrainiac.data.repository.impl.HighScoreRepositoryImpl
import com.anafthdev.mathbrainiac.data.repository.impl.SettingPreferenceRepositoryImpl
import com.anafthdev.mathbrainiac.data.repository.impl.UserCredentialRepositoryImpl
import com.anafthdev.mathbrainiac.data.repository.impl.UserPreferenceRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindUserPreferenceRepository(
        repository: UserPreferenceRepositoryImpl
    ): UserPreferenceRepository

    @Binds
    abstract fun bindUserCredentialRepository(
        repository: UserCredentialRepositoryImpl
    ): UserCredentialRepository

    @Binds
    abstract fun bindSettingPreferenceRepository(
        repository: SettingPreferenceRepositoryImpl
    ): SettingPreferenceRepository

    @Binds
    abstract fun bindHighScoreRepository(
        repository: HighScoreRepositoryImpl
    ): HighScoreRepository

}
