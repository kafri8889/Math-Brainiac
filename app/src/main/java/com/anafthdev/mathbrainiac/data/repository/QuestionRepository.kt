package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.Question
import kotlinx.coroutines.flow.Flow

interface QuestionRepository {
    fun getQuestionsBySessionId(sessionId: Int): Flow<List<Question>>
    fun getQuestionById(id: Int): Flow<Question?>
    suspend fun updateQuestion(vararg question: Question)
    suspend fun deleteQuestion(vararg question: Question)
    suspend fun insertQuestion(vararg question: Question)
    suspend fun deleteAllQuestions()
}
