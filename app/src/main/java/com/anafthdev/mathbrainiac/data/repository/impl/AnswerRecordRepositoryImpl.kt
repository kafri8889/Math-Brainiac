package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datasource.local.AnswerRecordDao
import com.anafthdev.mathbrainiac.data.repository.AnswerRecordRepository
import com.anafthdev.mathbrainiac.model.AnswerRecord
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnswerRecordRepositoryImpl @Inject constructor(
    private val answerRecordDao: AnswerRecordDao
): AnswerRecordRepository {

    override fun getAnswerRecordsBySessionId(sessionId: Int): Flow<List<AnswerRecord>> {
        return answerRecordDao.getAnswerRecordsBySessionId(sessionId)
    }

    override fun getAnswerRecordById(id: Int): Flow<AnswerRecord?> {
        return answerRecordDao.getAnswerRecordById(id)
    }

    override suspend fun updateAnswerRecord(vararg answerRecord: AnswerRecord) {
        return answerRecordDao.updateAnswerRecord(*answerRecord)
    }

    override suspend fun insertAnswerRecord(vararg answerRecord: AnswerRecord) {
        return answerRecordDao.insertAnswerRecord(*answerRecord)
    }

    override suspend fun deleteAllAnswerRecords() {
        return answerRecordDao.deleteAllAnswerRecords()
    }
}
