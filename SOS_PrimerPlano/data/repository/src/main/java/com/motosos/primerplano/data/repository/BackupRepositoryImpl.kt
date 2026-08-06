package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.domain.offline.Backup
import com.motosos.driver.domain.repository.BackupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class BackupRepositoryImpl(
    private val cryptoManager: CryptoManager,
    private val clock: () -> Long = System::currentTimeMillis,
) : BackupRepository {

    private val lastBackup = MutableStateFlow<Backup?>(null)

    override fun observeLastBackup(): Flow<Backup?> = lastBackup.asStateFlow()

    override suspend fun createBackup(content: String): Backup {
        val encrypted = cryptoManager.encrypt(content)
        val backup = Backup(
            createdAt = clock(),
            encryptedContent = encrypted.initializationVector + SEPARATOR + encrypted.cipherText,
        )
        lastBackup.value = backup
        return backup
    }

    override suspend fun restoreLast(): Backup? = lastBackup.value

    override suspend fun clearBackup(): Boolean {
        val existed = lastBackup.value != null
        lastBackup.value = null
        return existed
    }

    suspend fun decryptBackup(backup: Backup): String {
        val separator = backup.encryptedContent.indexOf(SEPARATOR)
        require(separator > 0) { "Backup cifrado invalido" }
        val result = EncryptionResult(
            cipherText = backup.encryptedContent.substring(separator + SEPARATOR.length),
            initializationVector = backup.encryptedContent.substring(0, separator),
        )
        return cryptoManager.decrypt(result)
    }

    private companion object {
        const val SEPARATOR = "."
    }
}
