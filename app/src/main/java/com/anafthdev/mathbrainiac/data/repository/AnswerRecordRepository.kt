package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.AnswerRecord
import kotlinx.coroutines.flow.Flow

interface AnswerRecordRepository {
    fun getAnswerRecordsBySessionId(sessionId: Int): Flow<List<AnswerRecord>>
    fun getAnswerRecordById(id: Int): Flow<AnswerRecord?>

    /**
     * @param answer [AnswerRecord.answer]
     * @param timeLeft [AnswerRecord.timeLeft]
     */
    suspend fun updateAnswerRecord(questionID: Int, answer: String? = null, timeLeft: Int? = null)
    suspend fun updateAnswerRecord(vararg answerRecord: AnswerRecord)
    suspend fun insertAnswerRecord(vararg answerRecord: AnswerRecord)
    suspend fun deleteAllAnswerRecords()
}
