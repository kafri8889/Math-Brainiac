package com.anafthdev.mathbrainiac.data.repository.impl

import androidx.sqlite.db.SimpleSQLiteQuery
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

    override suspend fun updateAnswerRecord(questionID: Int, answer: String?, timeLeft: Int?) {
        if (answer == null && timeLeft == null) throw IllegalArgumentException(
            "at least one of argument cannot be null"
        )

        val args = arrayListOf<Any>()
        val argsQuery = StringBuilder().apply {
            if (answer != null) {
                append("answer = ?, ")
                args.add(answer)
            }

            if (timeLeft != null) {
                append("timeLeft = ?, ")
                args.add(timeLeft)
            }
        }.run { substring(0, length - 2) }  // Remove the last comma

        answerRecordDao.updateAnswerRecords(
            query = SimpleSQLiteQuery(
                query = "UPDATE AnswerRecord SET $argsQuery WHERE questionId = ?",
                bindArgs = args.apply { add(questionID) }.toTypedArray()
            )
        )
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
