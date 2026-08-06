package com.motosos.driver.domain.repository

import com.motosos.driver.domain.privacy.ConsentType
import com.motosos.driver.domain.privacy.PrivacyPolicy
import com.motosos.driver.domain.privacy.UserConsent
import kotlinx.coroutines.flow.Flow

interface ConsentRepository {
    fun observeConsents(): Flow<List<UserConsent>>

    fun observePrivacyPolicy(): Flow<PrivacyPolicy>

    suspend fun grantConsent(type: ConsentType): UserConsent

    suspend fun denyConsent(type: ConsentType): UserConsent

    suspend fun revokeConsent(type: ConsentType): UserConsent

    suspend fun deleteUserData(): Boolean
}
