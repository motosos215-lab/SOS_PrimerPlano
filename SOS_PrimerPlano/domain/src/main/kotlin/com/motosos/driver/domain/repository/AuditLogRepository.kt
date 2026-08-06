package com.motosos.driver.domain.repository

import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.audit.AuditLogEntry
import kotlinx.coroutines.flow.Flow

interface AuditLogRepository {
    fun observeLog(): Flow<List<AuditLogEntry>>

    suspend fun record(
        action: AuditAction,
        entityId: String? = null,
        actorId: String? = null,
        details: String? = null,
    ): AuditLogEntry

    suspend fun clearLog(): Boolean
}
