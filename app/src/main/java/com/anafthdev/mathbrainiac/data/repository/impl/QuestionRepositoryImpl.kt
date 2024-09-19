package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datasource.local.QuestionDao
import com.anafthdev.mathbrainiac.data.repository.QuestionRepository
import com.anafthdev.mathbrainiac.model.Question
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class QuestionRepositoryImpl @Inject constructor(
    private val questionDao: QuestionDao
): QuestionRepository {

    override fun getQuestionsBySessionId(sessionId: Int): Flow<List<Question>> {
        return questionDao.getQuestionsBySessionId(sessionId)
    }

    override fun getQuestionById(id: Int): Flow<Question?> {
        return questionDao.getQuestionById(id)
    }

    override suspend fun updateQuestion(vararg question: Question) {
        return questionDao.updateQuestion(*question)
    }

    override suspend fun deleteQuestion(vararg question: Question) {
        return questionDao.deleteQuestion(*question)
    }

    override suspend fun insertQuestion(vararg question: Question) {
        return questionDao.insertQuestion(*question)
    }

    override suspend fun deleteAllQuestions() {
        return questionDao.deleteAllQuestions()
    }
}
