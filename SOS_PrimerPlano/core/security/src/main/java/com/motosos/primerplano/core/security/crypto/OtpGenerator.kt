package com.motosos.driver.core.security.crypto

import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OtpGenerator @Inject constructor(
    private val codeLength: Int = DEFAULT_CODE_LENGTH,
    private val ttlMillis: Long = DEFAULT_TTL_MILLIS,
) {

    fun generate(): String {
        val random = SecureRandom()
        return (0 until codeLength).joinToString("") { random.nextInt(10).toString() }
    }

    fun isValidFormat(code: String): Boolean =
        code.length == codeLength && code.all { it.isDigit() }

    fun isExpired(issuedAt: Long, now: Long): Boolean = now - issuedAt > ttlMillis

    fun ttlMillis(): Long = ttlMillis

    companion object {
        private const val DEFAULT_CODE_LENGTH = 6
        private const val DEFAULT_TTL_MILLIS = 5 * 60 * 1000L
    }
}
