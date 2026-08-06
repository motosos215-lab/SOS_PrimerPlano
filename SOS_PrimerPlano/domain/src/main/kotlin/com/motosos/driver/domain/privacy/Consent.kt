package com.motosos.driver.domain.privacy

enum class ConsentType {
    Location,
    Notifications,
    Sensors,
    BackgroundMonitoring,
}

enum class ConsentStatus {
    NotAsked,
    Granted,
    Denied,
    Revoked,
}

data class UserConsent(
    val type: ConsentType,
    val status: ConsentStatus = ConsentStatus.NotAsked,
    val grantedAt: Long? = null,
    val revokedAt: Long? = null,
)
