package com.motosos.driver.core.security.crypto

data class EncryptionResult(
    val cipherText: String,
    val initializationVector: String,
)
