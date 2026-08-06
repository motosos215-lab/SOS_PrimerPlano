package com.motosos.driver.domain.security

data class OtpChallenge(
    val id: String,
    val sentTo: String,
    val code: String,
    val issuedAt: Long,
    val expiresAt: Long,
    val attempts: Int = 0,
)
