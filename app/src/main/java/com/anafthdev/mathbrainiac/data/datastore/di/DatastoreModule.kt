package com.anafthdev.mathbrainiac.data.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import com.anafthdev.mathbrainiac.data.datastore.HighScoreSerializer
import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.PowerUpPreferenceSerializer
import com.anafthdev.mathbrainiac.data.datastore.ProtoHighScore
import com.anafthdev.mathbrainiac.data.datastore.ProtoPowerUpPreference
import com.anafthdev.mathbrainiac.data.datastore.ProtoSettingPreference
import com.anafthdev.mathbrainiac.data.datastore.ProtoUserCredential
import com.anafthdev.mathbrainiac.data.datastore.ProtoUserPreference
import com.anafthdev.mathbrainiac.data.datastore.SettingPreferenceSerializer
import com.anafthdev.mathbrainiac.data.datastore.UserCredentialSerializer
import com.anafthdev.mathbrainiac.data.datastore.UserPreferenceSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatastoreModule {

    @Provides
    @Singleton
    fun provideUserPreferenceDatastore(
        @ApplicationContext context: Context,
    ): DataStore<ProtoUserPreference> = DataStoreFactory.create(
        serializer = UserPreferenceSerializer,
        corruptionHandler = UserPreferenceSerializer.corruptionHandler,
        produceFile = { context.dataStoreFile("user_preference.pb") }
    )

    @Provides
    @Singleton
    fun provideUserCredentialDatastore(
        @ApplicationContext context: Context,
    ): DataStore<ProtoUserCredential> = DataStoreFactory.create(
        serializer = UserCredentialSerializer,
        corruptionHandler = UserCredentialSerializer.corruptionHandler,
        produceFile = { context.dataStoreFile("user_credential.pb") }
    )

    @Provides
    @Singleton
    fun provideSettingPreferenceDatastore(
        @ApplicationContext context: Context,
    ): DataStore<ProtoSettingPreference> = DataStoreFactory.create(
        serializer = SettingPreferenceSerializer,
        corruptionHandler = SettingPreferenceSerializer.corruptionHandler,
        produceFile = { context.dataStoreFile("setting_preference.pb") }
    )

    @Provides
    @Singleton
    fun provideHighScoreDatastore(
        @ApplicationContext context: Context,
    ): DataStore<ProtoHighScore> = DataStoreFactory.create(
        serializer = HighScoreSerializer,
        corruptionHandler = HighScoreSerializer.corruptionHandler,
        produceFile = { context.dataStoreFile("high_score.pb") }
    )

    @Provides
    @Singleton
    fun providePowerUpPreferenceDatastore(
        @ApplicationContext context: Context,
    ): DataStore<ProtoPowerUpPreference> = DataStoreFactory.create(
        serializer = PowerUpPreferenceSerializer,
        corruptionHandler = PowerUpPreferenceSerializer.corruptionHandler,
        produceFile = { context.dataStoreFile("power_up_pref.pb") }
    )

    @Provides
    @Singleton
    fun provideMbPreferenceDataSource(
        userPreferenceDataStore: DataStore<ProtoUserPreference>,
        userCredentialDataStore: DataStore<ProtoUserCredential>,
        settingPreferenceDataStore: DataStore<ProtoSettingPreference>,
        highScoreDataStore: DataStore<ProtoHighScore>,
        powerUpPreferenceDataStore: DataStore<ProtoPowerUpPreference>,
    ): MbPreferenceDataSource = MbPreferenceDataSource(
        userPreferenceDataStore,
        userCredentialDataStore,
        settingPreferenceDataStore,
        highScoreDataStore,
        powerUpPreferenceDataStore
    )

}
