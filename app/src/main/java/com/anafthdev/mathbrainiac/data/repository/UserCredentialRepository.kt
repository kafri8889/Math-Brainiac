package com.anafthdev.mathbrainiac.data.repository

import com.anafthdev.mathbrainiac.model.UserCredential
import kotlinx.coroutines.flow.Flow

interface UserCredentialRepository {

    val userCredential: Flow<UserCredential>

    suspend fun setUsername(username: (UserCredential) -> String)

    suspend fun setProfileUrl(url: (UserCredential) -> String)

}
