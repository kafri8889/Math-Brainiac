package com.anafthdev.data.di

import com.anafthdev.data.repository.HighScoreRepository
import com.anafthdev.data.repository.SettingPreferenceRepository
import com.anafthdev.data.repository.UserCredentialRepository
import com.anafthdev.data.repository.UserPreferenceRepository
import com.anafthdev.data.repository.impl.HighScoreRepositoryImpl
import com.anafthdev.data.repository.impl.SettingPreferenceRepositoryImpl
import com.anafthdev.data.repository.impl.UserCredentialRepositoryImpl
import com.anafthdev.data.repository.impl.UserPreferenceRepositoryImpl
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
