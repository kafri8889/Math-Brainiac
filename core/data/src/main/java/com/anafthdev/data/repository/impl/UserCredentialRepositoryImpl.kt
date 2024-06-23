package com.anafthdev.data.repository.impl

import com.anafthdev.data.repository.UserCredentialRepository
import com.anafthdev.datastore.MbPreferenceDataSource
import com.anafthdev.model.UserCredential
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserCredentialRepositoryImpl @Inject constructor(
    private val mbPreferenceDataSource: MbPreferenceDataSource
): UserCredentialRepository {

    override val userCredential: Flow<UserCredential>
        get() = mbPreferenceDataSource.userCredential.map {
            UserCredential(it.username, it.profileUrl)
        }

    override suspend fun setUsername(username: String) {
        mbPreferenceDataSource.setUsername(username)
    }

    override suspend fun setProfileUrl(url: String) {
        mbPreferenceDataSource.setProfileUrl(url)
    }
}