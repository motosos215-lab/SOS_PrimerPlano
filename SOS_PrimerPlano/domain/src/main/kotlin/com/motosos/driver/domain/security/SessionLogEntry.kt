package com.motosos.driver.domain.security

enum class SessionAction {
    Login,
    Logout,
    OtpRequested,
    OtpVerified,
    SessionExpired,
    AccessRevoked,
}

data class SessionLogEntry(
    val id: String,
    val userId: String,
    val action: SessionAction,
    val detail: String? = null,
    val occurredAt: Long,
)
