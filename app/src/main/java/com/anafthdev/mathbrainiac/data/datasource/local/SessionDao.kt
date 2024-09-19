package com.anafthdev.mathbrainiac.data.datasource.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.sqlite.db.SimpleSQLiteQuery
import com.anafthdev.mathbrainiac.model.Session
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @RawQuery(observedEntities = [Session::class])
    fun getAllSessions(query: SimpleSQLiteQuery): Flow<List<Session>>

    @Query("select * from session where id = :id")
    fun getSessionById(id: Int): Flow<Session?>

    @Update(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateSession(vararg session: Session)

    @Delete
    suspend fun deleteSession(vararg session: Session)

    @Query("delete from session")
    suspend fun deleteAllSessions()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(vararg session: Session)
}
