package com.motosos.driver.domain.security

enum class SessionStatus {
    Active,
    Expired,
    Revoked,
}

data class UserSession(
    val id: String,
    val userId: String,
    val role: UserRole,
    val token: String,
    val issuedAt: Long,
    val expiresAt: Long,
    val status: SessionStatus = SessionStatus.Active,
) {
    fun isActive(now: Long): Boolean = status == SessionStatus.Active && now < expiresAt
}
