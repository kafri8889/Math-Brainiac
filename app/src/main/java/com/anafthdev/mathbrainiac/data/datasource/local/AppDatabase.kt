package com.anafthdev.mathbrainiac.data.datasource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.anafthdev.mathbrainiac.model.AnswerRecord
import com.anafthdev.mathbrainiac.model.Question
import com.anafthdev.mathbrainiac.model.Session

@Database(
    version = 1,
    exportSchema = false,
    entities = [
        Session::class,
        Question::class,
        AnswerRecord::class
    ]
)
@TypeConverters(DatabaseTypeConverters::class)
abstract class AppDatabase: RoomDatabase() {

    abstract fun sessionDao(): SessionDao
    abstract fun questionDao(): QuestionDao
    abstract fun answerRecordDao(): AnswerRecordDao

}
