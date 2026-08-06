package com.motosos.driver.data.repository

import com.motosos.driver.domain.privacy.ConsentStatus
import com.motosos.driver.domain.privacy.ConsentType
import com.motosos.driver.domain.privacy.SensingPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentRepositoryImplTest {

    @Test
    fun `consents start as not asked for every type`() = runTest {
        val repo = ConsentRepositoryImpl()

        val consents = repo.observeConsents().first()

        assertEquals(ConsentType.entries.size, consents.size)
        assertTrue(consents.all { it.status == ConsentStatus.NotAsked })
    }

    @Test
    fun `grantConsent sets status granted with timestamp`() = runTest {
        val repo = ConsentRepositoryImpl(clock = { 5_000L })

        val granted = repo.grantConsent(ConsentType.Location)

        assertEquals(ConsentStatus.Granted, granted.status)
        assertEquals(5_000L, granted.grantedAt)
        assertEquals(
            ConsentStatus.Granted,
            repo.observeConsents().first().first { it.type == ConsentType.Location }.status,
        )
    }

    @Test
    fun `revokeConsent sets revoked and keeps grant date`() = runTest {
        val repo = ConsentRepositoryImpl()
        repo.grantConsent(ConsentType.Sensors)

        val revoked = repo.revokeConsent(ConsentType.Sensors)

        assertEquals(ConsentStatus.Revoked, revoked.status)
        assertTrue(revoked.grantedAt != null)
        assertTrue(revoked.revokedAt != null)
    }

    @Test
    fun `deleteUserData resets all consents`() = runTest {
        val repo = ConsentRepositoryImpl()
        repo.grantConsent(ConsentType.Location)
        repo.grantConsent(ConsentType.Notifications)

        assertTrue(repo.deleteUserData())
        assertTrue(repo.observeConsents().first().all { it.status == ConsentStatus.NotAsked })
    }

    @Test
    fun `privacy policy is exposed`() = runTest {
        val repo = ConsentRepositoryImpl()

        val policy = repo.observePrivacyPolicy().first()

        assertTrue(policy.version.isNotBlank())
        assertTrue(policy.minimumRequiredData.isNotEmpty())
    }

    @Test
    fun `sensing policy only enables during active trip with core consents`() = runTest {
        val repo = ConsentRepositoryImpl()
        val consents = repo.observeConsents().first()

        assertFalse(SensingPolicy.isSensingEnabled(tripActive = false, consents = consents))

        repo.grantConsent(ConsentType.Location)
        repo.grantConsent(ConsentType.Notifications)
        repo.grantConsent(ConsentType.Sensors)
        val granted = repo.observeConsents().first()

        assertFalse(SensingPolicy.isSensingEnabled(tripActive = false, consents = granted))
        assertTrue(SensingPolicy.isSensingEnabled(tripActive = true, consents = granted))

        repo.revokeConsent(ConsentType.Location)
        val afterRevoke = repo.observeConsents().first()
        assertFalse(SensingPolicy.isSensingEnabled(tripActive = true, consents = afterRevoke))
    }
}
