package com.motosos.driver.data.repository

import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.audit.AuditLogEntry
import com.motosos.driver.domain.repository.AuditLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

object NoopAuditLogRepository : AuditLogRepository {
    override fun observeLog(): Flow<List<AuditLogEntry>> = flowOf(emptyList())

    override suspend fun record(
        action: AuditAction,
        entityId: String?,
        actorId: String?,
        details: String?,
    ): AuditLogEntry = AuditLogEntry(
        id = "noop",
        action = action,
        entityId = entityId,
        actorId = actorId,
        timestamp = 0L,
        details = details,
    )

    override suspend fun clearLog(): Boolean = false
}
