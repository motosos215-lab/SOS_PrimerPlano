package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.PasswordHasher
import com.motosos.driver.core.security.storage.InMemorySecurePreferences
import com.motosos.driver.core.security.storage.SecureSessionKeys
import com.motosos.driver.core.security.util.RateLimiter
import com.motosos.driver.domain.security.SessionAction
import com.motosos.driver.domain.security.SessionStatus
import com.motosos.driver.domain.security.UserRole
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionRepositoryImplTest {

    private var now = 1_000_000L

    private fun repository(
        sessionDurationMillis: Long = 30 * 60 * 1000L,
        rateLimiter: RateLimiter = RateLimiter(),
    ) = SessionRepositoryImpl(
        passwordHasher = PasswordHasher(defaultIterations = 1_000),
        otpGenerator = com.motosos.driver.core.security.crypto.OtpGenerator(),
        tokenGenerator = com.motosos.driver.core.security.crypto.SecureTokenGenerator(),
        securePreferences = InMemorySecurePreferences(),
        rateLimiter = rateLimiter,
        clock = { now },
        sessionDurationMillis = sessionDurationMillis,
        auditLogRepository = NoopAuditLogRepository,
    )

    @Test
    fun `provisionUser starts an active session with role`() = runTest {
        val repo = repository()

        val session = repo.provisionUser("conductor", "clave-segura", UserRole.Driver)

        assertEquals(UserRole.Driver, session.role)
        assertEquals(SessionStatus.Active, session.status)
        assertEquals(session.token, repo.observeSession().first()?.token)
    }

    @Test
    fun `login with correct password returns active session and persists token`() = runTest {
        val prefs = InMemorySecurePreferences()
        val repo = SessionRepositoryImpl(
            passwordHasher = PasswordHasher(defaultIterations = 1_000),
            otpGenerator = com.motosos.driver.core.security.crypto.OtpGenerator(),
            tokenGenerator = com.motosos.driver.core.security.crypto.SecureTokenGenerator(),
            securePreferences = prefs,
            rateLimiter = RateLimiter(),
            clock = { now },
            sessionDurationMillis = 30 * 60 * 1000L,
            auditLogRepository = NoopAuditLogRepository,
        )
        repo.provisionUser("conductor", "clave", UserRole.Driver)
        repo.logout()

        val session = repo.login("conductor", "clave")

        assertEquals(SessionStatus.Active, session.status)
        assertEquals(session.token, prefs.getString(SecureSessionKeys.ACCESS_TOKEN))
    }

    @Test
    fun `login with wrong password throws`() = runTest {
        val repo = repository()
        repo.provisionUser("conductor", "clave", UserRole.Driver)
        repo.logout()

        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking {
                repo.login("conductor", "incorrecta")
            }
        }
    }

    @Test
    fun `logout revokes the session and clears stored token`() = runTest {
        val prefs = InMemorySecurePreferences()
        val repo = SessionRepositoryImpl(
            passwordHasher = PasswordHasher(defaultIterations = 1_000),
            otpGenerator = com.motosos.driver.core.security.crypto.OtpGenerator(),
            tokenGenerator = com.motosos.driver.core.security.crypto.SecureTokenGenerator(),
            securePreferences = prefs,
            rateLimiter = RateLimiter(),
            clock = { now },
            sessionDurationMillis = 30 * 60 * 1000L,
            auditLogRepository = NoopAuditLogRepository,
        )
        repo.provisionUser("conductor", "clave", UserRole.Driver)

        val revoked = repo.logout()

        assertEquals(SessionStatus.Revoked, revoked?.status)
        assertNull(prefs.getString(SecureSessionKeys.ACCESS_TOKEN))
        assertNull(repo.observeSession().first())
    }

    @Test
    fun `session expires after duration`() = runTest {
        val repo = repository(sessionDurationMillis = 1_000)
        repo.provisionUser("conductor", "clave", UserRole.Driver)

        now += 1_001

        assertEquals(SessionStatus.Expired, repo.observeSession().first()?.status)
    }

    @Test
    fun `requestOtp returns a six digit challenge with expiry`() = runTest {
        val repo = repository()

        val challenge = repo.requestOtp("+52 55 1234 5678")

        assertEquals(6, challenge.code.length)
        assertTrue(challenge.code.all { it.isDigit() })
        assertTrue(challenge.expiresAt > challenge.issuedAt)
    }

    @Test
    fun `verifyOtp accepts the right code and rejects wrong ones`() = runTest {
        val repo = repository()
        val challenge = repo.requestOtp("+52 55 1234 5678")

        assertTrue(repo.verifyOtp(challenge.id, challenge.code))
        assertFalse(repo.verifyOtp("otp-inexistente", challenge.code))
    }

    @Test
    fun `verifyOtp blocks after max attempts`() = runTest {
        val repo = repository()
        val challenge = repo.requestOtp("+52 55 1234 5678")

        assertFalse(repo.verifyOtp(challenge.id, "000000"))
        assertFalse(repo.verifyOtp(challenge.id, "000000"))
        assertFalse(repo.verifyOtp(challenge.id, "000000"))
        assertFalse(repo.verifyOtp(challenge.id, challenge.code))
    }

    @Test
    fun `expireSession marks expired and removes token`() = runTest {
        val prefs = InMemorySecurePreferences()
        val repo = SessionRepositoryImpl(
            passwordHasher = PasswordHasher(defaultIterations = 1_000),
            otpGenerator = com.motosos.driver.core.security.crypto.OtpGenerator(),
            tokenGenerator = com.motosos.driver.core.security.crypto.SecureTokenGenerator(),
            securePreferences = prefs,
            rateLimiter = RateLimiter(),
            clock = { now },
            sessionDurationMillis = 30 * 60 * 1000L,
            auditLogRepository = NoopAuditLogRepository,
        )
        repo.provisionUser("conductor", "clave", UserRole.Driver)

        val expired = repo.expireSession()

        assertEquals(SessionStatus.Expired, expired?.status)
        assertNull(prefs.getString(SecureSessionKeys.ACCESS_TOKEN))
    }

    @Test
    fun `revokeAccess only revokes the matching user session`() = runTest {
        val repo = repository()
        repo.provisionUser("conductor", "clave", UserRole.Driver)
        val current = repo.observeSession().first()!!

        assertFalse(repo.revokeAccess("user-otro"))
        assertTrue(repo.revokeAccess(current.userId))
        assertNull(repo.observeSession().first())
    }

    @Test
    fun `login is rate limited`() = runTest {
        var limiterNow = 0L
        val repo = repository(rateLimiter = RateLimiter(clock = { limiterNow }))
        repo.provisionUser("conductor", "clave", UserRole.Driver)
        repo.logout()

        repeat(5) { runCatching { repo.login("conductor", "incorrecta") } }

        assertThrows(IllegalStateException::class.java) {
            kotlinx.coroutines.runBlocking {
                repo.login("conductor", "clave")
            }
        }
    }

    @Test
    fun `session log records login and logout`() = runTest {
        val repo = repository()
        repo.provisionUser("conductor", "clave", UserRole.Driver)
        repo.logout()

        val actions = repo.observeSessionLog().first().map { it.action }

        assertTrue(actions.contains(SessionAction.Login))
        assertTrue(actions.contains(SessionAction.Logout))
    }
}
