package com.motosos.driver.core.security.crypto

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PasswordHasher @Inject constructor(
    private val defaultIterations: Int = DEFAULT_ITERATIONS,
) {

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        val derived = pbkdf2(password, salt, defaultIterations)
        return PREFIX + SEPARATOR + defaultIterations + SEPARATOR +
            salt.toHex() + SEPARATOR + derived.toHex()
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(SEPARATOR)
        if (parts.size != 4 || parts[0] != PREFIX) return false
        val iterations = parts[1].toIntOrNull() ?: return false
        if (iterations < MIN_ITERATIONS) return false
        val salt = parts[2].fromHex() ?: return false
        val expected = parts[3].fromHex() ?: return false
        return constantTimeEquals(pbkdf2(password, salt, iterations), expected)
    }

    private fun pbkdf2(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        return factory.generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].toInt() xor b[i].toInt())
        return diff == 0
    }

    companion object {
        private const val ALGORITHM = "PBKDF2WithHmacSHA256"
        private const val PREFIX = "pbkdf2_sha256"
        private const val SEPARATOR = "$"
        private const val DEFAULT_ITERATIONS = 100_000
        private const val MIN_ITERATIONS = 1_000
        private const val SALT_BYTES = 16
        private const val KEY_LENGTH_BITS = 256
    }
}
