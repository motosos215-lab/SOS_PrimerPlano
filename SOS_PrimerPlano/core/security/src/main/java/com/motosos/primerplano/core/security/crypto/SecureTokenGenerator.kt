package com.motosos.driver.core.security.crypto

import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureTokenGenerator @Inject constructor() {

    fun generate(byteLength: Int = DEFAULT_BYTE_LENGTH): String {
        val bytes = ByteArray(byteLength)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    companion object {
        private const val DEFAULT_BYTE_LENGTH = 32
    }
}
