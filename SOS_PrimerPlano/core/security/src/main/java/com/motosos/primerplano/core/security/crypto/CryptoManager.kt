package com.motosos.driver.core.security.crypto

interface CryptoManager {
    suspend fun encrypt(plainText: String): EncryptionResult
    suspend fun decrypt(result: EncryptionResult): String
}
