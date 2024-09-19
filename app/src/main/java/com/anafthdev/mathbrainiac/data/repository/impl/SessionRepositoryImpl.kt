package com.anafthdev.mathbrainiac.data.repository.impl

import androidx.sqlite.db.SimpleSQLiteQuery
import com.anafthdev.mathbrainiac.data.SortType
import com.anafthdev.mathbrainiac.data.datasource.local.SessionDao
import com.anafthdev.mathbrainiac.data.repository.SessionRepository
import com.anafthdev.mathbrainiac.model.Session
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao
): SessionRepository {

    override fun getAllSessions(sortType: SortType): Flow<List<Session>> {
        return sessionDao.getAllSessions(
            SimpleSQLiteQuery("SELECT * FROM Session ORDER BY createdAt ${sortType.sqlQuery}")
        )
    }

    override fun getSessionById(id: Int): Flow<Session?> {
        return sessionDao.getSessionById(id)
    }

    override suspend fun updateSession(vararg session: Session) {
        return sessionDao.updateSession(*session)
    }

    override suspend fun deleteSession(vararg session: Session) {
        return sessionDao.deleteSession(*session)
    }

    override suspend fun insertSession(vararg session: Session) {
        return sessionDao.insertSession(*session)
    }

    override suspend fun deleteAllSessions() {
        return sessionDao.deleteAllSessions()
    }
}
