package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.OtpGenerator
import com.motosos.driver.core.security.crypto.PasswordHasher
import com.motosos.driver.core.security.crypto.SecureTokenGenerator
import com.motosos.driver.core.security.storage.SecurePreferences
import com.motosos.driver.core.security.storage.SecureSessionKeys
import com.motosos.driver.core.security.util.RateLimiter
import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.repository.AuditLogRepository
import com.motosos.driver.domain.repository.SessionRepository
import com.motosos.driver.domain.security.OtpChallenge
import com.motosos.driver.domain.security.SessionAction
import com.motosos.driver.domain.security.SessionLogEntry
import com.motosos.driver.domain.security.SessionStatus
import com.motosos.driver.domain.security.UserRole
import com.motosos.driver.domain.security.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val passwordHasher: PasswordHasher,
    private val otpGenerator: OtpGenerator,
    private val tokenGenerator: SecureTokenGenerator,
    private val securePreferences: SecurePreferences,
    private val rateLimiter: RateLimiter,
    private val clock: () -> Long,
    @Named(SESSION_DURATION_QUALIFIER) private val sessionDurationMillis: Long,
    private val auditLogRepository: AuditLogRepository,
) : SessionRepository {

    private data class UserRecord(
        val userId: String,
        val username: String,
        val passwordHash: String,
        val role: UserRole,
    )

    private val users = MutableStateFlow<Map<String, UserRecord>>(emptyMap())
    private val session = MutableStateFlow<UserSession?>(null)
    private val sessionLog = MutableStateFlow<List<SessionLogEntry>>(emptyList())
    private val otpChallenges = mutableMapOf<String, OtpChallenge>()

    override fun observeSession(): Flow<UserSession?> =
        session.asStateFlow().map { currentSessionValidated() }

    override suspend fun provisionUser(username: String, password: String, role: UserRole): UserSession {
        val normalized = username.trim()
        require(normalized.isNotBlank()) { "El usuario no puede estar vacio" }
        require(password.isNotBlank()) { "La contrasena no puede estar vacia" }
        val usersById = users.value
        if (usersById.values.any { it.username.equals(normalized, ignoreCase = true) }) {
            throw IllegalArgumentException("El usuario ya existe")
        }
        val record = UserRecord(
            userId = "user-${clock()}",
            username = normalized,
            passwordHash = passwordHasher.hash(password),
            role = role,
        )
        users.update { it + (record.userId to record) }
        auditLogRepository.record(
            action = AuditAction.AccountCreated,
            entityId = record.userId,
            actorId = record.userId,
            details = "Cuenta creada para ${record.username} con rol ${record.role}",
        )
        return startSession(record)
    }

    override suspend fun login(username: String, password: String): UserSession {
        val normalized = username.trim()
        val record = users.value.values.firstOrNull {
            it.username.equals(normalized, ignoreCase = true)
        } ?: throw IllegalArgumentException("Credenciales invalidas")
        if (!rateLimiter.allow("login:$normalized", MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW_MILLIS)) {
            throw IllegalStateException("Demasiados intentos de inicio de sesion")
        }
        if (!passwordHasher.verify(password, record.passwordHash)) {
            throw IllegalArgumentException("Credenciales invalidas")
        }
        return startSession(record)
    }

    override suspend fun logout(): UserSession? {
        val current = currentSessionValidated() ?: return null
        session.value = null
        securePreferences.remove(SecureSessionKeys.ACCESS_TOKEN)
        val revoked = current.copy(status = SessionStatus.Revoked)
        appendLog(current.userId, SessionAction.Logout, null)
        return revoked
    }

    override suspend fun requestOtp(sentTo: String): OtpChallenge {
        val normalized = sentTo.trim()
        if (!rateLimiter.allow("otp:$normalized", MAX_OTP_REQUESTS, OTP_REQUEST_WINDOW_MILLIS)) {
            throw IllegalStateException("Demasiadas solicitudes de codigo")
        }
        val now = clock()
        val code = otpGenerator.generate()
        val challenge = OtpChallenge(
            id = "otp-${now}",
            sentTo = normalized,
            code = code,
            issuedAt = now,
            expiresAt = now + otpGenerator.ttlMillis(),
        )
        otpChallenges[challenge.id] = challenge
        appendLog(currentUserRecord()?.userId, SessionAction.OtpRequested, normalized)
        return challenge
    }

    override suspend fun verifyOtp(challengeId: String, code: String): Boolean {
        val challenge = otpChallenges[challengeId] ?: return false
        val now = clock()
        if (now > challenge.expiresAt) return false
        if (challenge.attempts >= MAX_OTP_ATTEMPTS) return false
        if (!otpGenerator.isValidFormat(code) || code != challenge.code) {
            otpChallenges[challengeId] = challenge.copy(attempts = challenge.attempts + 1)
            return false
        }
        appendLog(currentUserRecord()?.userId, SessionAction.OtpVerified, challenge.sentTo)
        otpChallenges.remove(challengeId)
        return true
    }

    override suspend fun expireSession(): UserSession? {
        val current = currentSessionValidated() ?: return null
        val expired = current.copy(status = SessionStatus.Expired)
        session.value = expired
        securePreferences.remove(SecureSessionKeys.ACCESS_TOKEN)
        appendLog(current.userId, SessionAction.SessionExpired, null)
        return expired
    }

    override suspend fun revokeAccess(userId: String): Boolean {
        val current = session.value ?: return false
        if (current.userId != userId) return false
        val revoked = current.copy(status = SessionStatus.Revoked)
        session.value = null
        securePreferences.remove(SecureSessionKeys.ACCESS_TOKEN)
        appendLog(userId, SessionAction.AccessRevoked, null)
        return true
    }

    override fun observeSessionLog(): Flow<List<SessionLogEntry>> = sessionLog.asStateFlow()

    private suspend fun startSession(record: UserRecord): UserSession {
        val now = clock()
        val token = tokenGenerator.generate()
        securePreferences.putString(SecureSessionKeys.ACCESS_TOKEN, token)
        val active = UserSession(
            id = "session-${now}",
            userId = record.userId,
            role = record.role,
            token = token,
            issuedAt = now,
            expiresAt = now + sessionDurationMillis,
        )
        session.value = active
        appendLog(record.userId, SessionAction.Login, record.username)
        return active
    }

    private fun currentSessionValidated(): UserSession? {
        val current = session.value ?: return null
        if (current.status != SessionStatus.Active) return current
        if (clock() >= current.expiresAt) {
            val expired = current.copy(status = SessionStatus.Expired)
            session.value = expired
            appendLog(current.userId, SessionAction.SessionExpired, "Sesion expirada")
            return expired
        }
        return current
    }

    private fun currentUserRecord(): UserRecord? =
        session.value?.let { current -> users.value[current.userId] }

    private fun appendLog(userId: String?, action: SessionAction, detail: String?) {
        val actorId = userId ?: "anonymous"
        sessionLog.update { entries ->
            entries + SessionLogEntry(
                id = "slog-${clock()}-${entries.size}",
                userId = actorId,
                action = action,
                detail = detail,
                occurredAt = clock(),
            )
        }
    }

    private companion object {
        const val SESSION_DURATION_QUALIFIER = "session_duration"
        const val MAX_LOGIN_ATTEMPTS = 5
        const val LOGIN_WINDOW_MILLIS = 60_000L
        const val MAX_OTP_REQUESTS = 3
        const val OTP_REQUEST_WINDOW_MILLIS = 300_000L
        const val MAX_OTP_ATTEMPTS = 3
    }
}
