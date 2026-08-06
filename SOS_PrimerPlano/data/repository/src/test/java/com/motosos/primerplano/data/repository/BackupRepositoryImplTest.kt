package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRepositoryImplTest {

    @Test
    fun `last backup starts empty`() = runTest {
        val repo = BackupRepositoryImpl(FakeCryptoManager())

        assertNull(repo.observeLastBackup().first())
    }

    @Test
    fun `createBackup stores encrypted content`() = runTest {
        val repo = BackupRepositoryImpl(FakeCryptoManager())

        val backup = repo.createBackup("datos sensibles del conductor")

        assertTrue(backup.encryptedContent != "datos sensibles del conductor")
        assertEquals("datos sensibles del conductor", repo.decryptBackup(backup))
    }

    @Test
    fun `restoreLast returns the latest backup`() = runTest {
        val repo = BackupRepositoryImpl(FakeCryptoManager())
        repo.createBackup("primera version")

        val restored = repo.restoreLast()

        assertEquals("primera version", repo.decryptBackup(restored!!))
    }

    @Test
    fun `clearBackup removes the backup`() = runTest {
        val repo = BackupRepositoryImpl(FakeCryptoManager())
        repo.createBackup("primera version")

        assertTrue(repo.clearBackup())
        assertFalse(repo.clearBackup())
        assertNull(repo.observeLastBackup().first())
    }

    private class FakeCryptoManager : CryptoManager {
        override suspend fun encrypt(plainText: String): EncryptionResult =
            EncryptionResult(cipherText = plainText.reversed(), initializationVector = "iv-1")

        override suspend fun decrypt(result: EncryptionResult): String =
            result.cipherText.reversed()
    }
}
