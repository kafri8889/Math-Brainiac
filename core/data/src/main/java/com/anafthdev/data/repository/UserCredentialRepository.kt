package com.anafthdev.data.repository

import com.anafthdev.model.UserCredential
import kotlinx.coroutines.flow.Flow

interface UserCredentialRepository {

    val userCredential: Flow<UserCredential>

    suspend fun setUsername(username: String)

    suspend fun setProfileUrl(url: String)

}