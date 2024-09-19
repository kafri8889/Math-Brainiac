package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.data.SortType
import com.anafthdev.mathbrainiac.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getAllSessions(sortType: SortType): Flow<List<Session>>
    fun getSessionById(id: Int): Flow<Session?>
    suspend fun updateSession(vararg session: Session)
    suspend fun deleteSession(vararg session: Session)
    suspend fun insertSession(vararg session: Session)
    suspend fun deleteAllSessions()
}
