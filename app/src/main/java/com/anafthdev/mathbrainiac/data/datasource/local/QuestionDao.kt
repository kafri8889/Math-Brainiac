package com.anafthdev.mathbrainiac.data.datasource.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Query("select * from Question where sessionId = :sessionId")
    fun getQuestionsBySessionId(sessionId: Int): Flow<List<Question>>

    @Query("select * from Question where id = :id")
    fun getQuestionById(id: Int): Flow<Question?>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateQuestion(vararg question: Question)

    @Delete
    suspend fun deleteQuestion(vararg question: Question)

    @Query("delete from Question")
    suspend fun deleteAllQuestions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(vararg question: Question)
}
