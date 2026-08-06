package com.motosos.driver.domain.sync

import kotlinx.coroutines.flow.Flow

data class SyncResult(
    val sent: Int = 0,
    val failed: Int = 0,
    val skipped: Int = 0,
)

interface OfflineSyncCoordinator {
    fun observeNetworkAvailable(): Flow<Boolean>

    fun setNetworkAvailable(available: Boolean)

    suspend fun syncNow(): SyncResult
}
