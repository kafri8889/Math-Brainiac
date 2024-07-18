package com.anafthdev.mathbrainiac.data.repository.impl

import com.anafthdev.mathbrainiac.data.datastore.MbPreferenceDataSource
import com.anafthdev.mathbrainiac.data.datastore.ProtoUserCredential
import com.anafthdev.mathbrainiac.data.repository.UserCredentialRepository
import com.anafthdev.mathbrainiac.model.UserCredential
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

    override suspend fun setUsername(username: (UserCredential) -> String) {
        mbPreferenceDataSource.setUsername { username(it.toUserCredential()) }
    }

    override suspend fun setProfileUrl(url: (UserCredential) -> String) {
        mbPreferenceDataSource.setProfileUrl { url(it.toUserCredential()) }
    }
}

private fun ProtoUserCredential.toUserCredential() = UserCredential(
    username = username,
    profileUrl = profileUrl
)
