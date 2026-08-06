package com.motosos.driver.core.security.crypto

import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class CryptoManagerImpl @Inject constructor(
    private val keyStoreProvider: KeyStoreProvider,
) : CryptoManager {

    override suspend fun encrypt(plainText: String): EncryptionResult = withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        EncryptionResult(
            cipherText = Base64.encodeToString(encrypted, Base64.NO_WRAP),
            initializationVector = Base64.encodeToString(cipher.iv, Base64.NO_WRAP),
        )
    }

    override suspend fun decrypt(result: EncryptionResult): String = withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            Cipher.DECRYPT_MODE,
            secretKey(),
            GCMParameterSpec(
                GCM_TAG_LENGTH_BITS,
                Base64.decode(result.initializationVector, Base64.NO_WRAP),
            ),
        )
        val decrypted = cipher.doFinal(Base64.decode(result.cipherText, Base64.NO_WRAP))
        String(decrypted, Charsets.UTF_8)
    }

    private fun secretKey(): SecretKey {
        val alias = keyStoreProvider.getOrCreateKeyAlias()
        val keyStore = KeyStore.getInstance(KeyStoreProviderImpl.ANDROID_KEY_STORE)
            .apply { load(null) }
        return keyStore.getKey(alias, null) as SecretKey
    }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_TAG_LENGTH_BITS = 128
    }
}
