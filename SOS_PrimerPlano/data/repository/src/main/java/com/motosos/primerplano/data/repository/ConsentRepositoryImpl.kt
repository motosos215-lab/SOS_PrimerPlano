package com.motosos.driver.data.repository

import com.motosos.driver.domain.privacy.ConsentStatus
import com.motosos.driver.domain.privacy.ConsentType
import com.motosos.driver.domain.privacy.DefaultPrivacyPolicy
import com.motosos.driver.domain.privacy.PrivacyPolicy
import com.motosos.driver.domain.privacy.UserConsent
import com.motosos.driver.domain.repository.ConsentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class ConsentRepositoryImpl(
    private val clock: () -> Long = System::currentTimeMillis,
) : ConsentRepository {

    private val consents = MutableStateFlow(
        ConsentType.entries.map { UserConsent(type = it) },
    )

    override fun observeConsents(): Flow<List<UserConsent>> = consents.asStateFlow()

    override fun observePrivacyPolicy(): Flow<PrivacyPolicy> =
        consents.asStateFlow().map { DefaultPrivacyPolicy.current }

    override suspend fun grantConsent(type: ConsentType): UserConsent {
        val updated = UserConsent(
            type = type,
            status = ConsentStatus.Granted,
            grantedAt = clock(),
        )
        return updateConsent(updated)
    }

    override suspend fun denyConsent(type: ConsentType): UserConsent {
        val updated = UserConsent(
            type = type,
            status = ConsentStatus.Denied,
        )
        return updateConsent(updated)
    }

    override suspend fun revokeConsent(type: ConsentType): UserConsent {
        val updated = UserConsent(
            type = type,
            status = ConsentStatus.Revoked,
            grantedAt = consents.value.firstOrNull { it.type == type }?.grantedAt,
            revokedAt = clock(),
        )
        return updateConsent(updated)
    }

    override suspend fun deleteUserData(): Boolean {
        consents.update { ConsentType.entries.map { UserConsent(type = it) } }
        return true
    }

    private fun updateConsent(updated: UserConsent): UserConsent {
        consents.update { list ->
            list.map { if (it.type == updated.type) updated else it }
        }
        return updated
    }
}
