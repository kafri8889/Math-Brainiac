package com.anafthdev.mathbrainiac.data.datasource.local

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class LocalModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = Room.databaseBuilder(
        context = context,
        klass = AppDatabase::class.java,
        name = "app.db"
    ).build()

    @Provides
    @Singleton
    fun provideSessionDao(
        appDatabase: AppDatabase
    ): SessionDao = appDatabase.sessionDao()

    @Provides
    @Singleton
    fun provideQuestionDao(
        appDatabase: AppDatabase
    ): QuestionDao = appDatabase.questionDao()

    @Provides
    @Singleton
    fun provideAnswerRecordDao(
        appDatabase: AppDatabase
    ): AnswerRecordDao = appDatabase.answerRecordDao()

}
