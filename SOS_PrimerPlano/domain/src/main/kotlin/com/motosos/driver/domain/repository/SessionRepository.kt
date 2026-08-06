package com.motosos.driver.domain.repository

import com.motosos.driver.domain.security.OtpChallenge
import com.motosos.driver.domain.security.SessionLogEntry
import com.motosos.driver.domain.security.UserRole
import com.motosos.driver.domain.security.UserSession
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeSession(): Flow<UserSession?>

    suspend fun provisionUser(username: String, password: String, role: UserRole): UserSession

    suspend fun login(username: String, password: String): UserSession

    suspend fun logout(): UserSession?

    suspend fun requestOtp(sentTo: String): OtpChallenge

    suspend fun verifyOtp(challengeId: String, code: String): Boolean

    suspend fun expireSession(): UserSession?

    suspend fun revokeAccess(userId: String): Boolean

    fun observeSessionLog(): Flow<List<SessionLogEntry>>
}
