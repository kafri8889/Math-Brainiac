package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.AnswerRecord
import kotlinx.coroutines.flow.Flow

interface AnswerRecordRepository {
    fun getAnswerRecordsBySessionId(sessionId: Int): Flow<List<AnswerRecord>>
    fun getAnswerRecordById(id: Int): Flow<AnswerRecord?>
    suspend fun updateAnswerRecord(vararg answerRecord: AnswerRecord)
    suspend fun insertAnswerRecord(vararg answerRecord: AnswerRecord)
    suspend fun deleteAllAnswerRecords()
}
