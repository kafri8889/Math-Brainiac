package com.anafthdev.mathbrainiac.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.sqlite.db.SimpleSQLiteQuery
import com.anafthdev.mathbrainiac.model.AnswerRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AnswerRecordDao {

    @Query("select * from AnswerRecord where sessionId = :sessionId")
    fun getAnswerRecordsBySessionId(sessionId: Int): Flow<List<AnswerRecord>>

    @Query("select * from AnswerRecord where id = :id")
    fun getAnswerRecordById(id: Int): Flow<AnswerRecord?>

    @RawQuery(observedEntities = [AnswerRecord::class])
    suspend fun updateAnswerRecords(query: SimpleSQLiteQuery): Int

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateAnswerRecord(vararg answerRecord: AnswerRecord)

    @Query("delete from AnswerRecord")
    suspend fun deleteAllAnswerRecords()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnswerRecord(vararg answerRecord: AnswerRecord)

}
