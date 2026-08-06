package com.motosos.driver.domain.repository

import com.motosos.driver.domain.offline.Backup
import kotlinx.coroutines.flow.Flow

interface BackupRepository {
    fun observeLastBackup(): Flow<Backup?>

    suspend fun createBackup(content: String): Backup

    suspend fun restoreLast(): Backup?

    suspend fun clearBackup(): Boolean
}
