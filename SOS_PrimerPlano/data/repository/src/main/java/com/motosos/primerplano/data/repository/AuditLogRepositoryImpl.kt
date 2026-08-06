package com.motosos.driver.data.repository

import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.audit.AuditLogEntry
import com.motosos.driver.domain.repository.AuditLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class AuditLogRepositoryImpl(
    private val clock: () -> Long = System::currentTimeMillis,
) : AuditLogRepository {

    private val entries = MutableStateFlow<List<AuditLogEntry>>(emptyList())

    override fun observeLog(): Flow<List<AuditLogEntry>> = entries.asStateFlow()

    override suspend fun record(
        action: AuditAction,
        entityId: String?,
        actorId: String?,
        details: String?,
    ): AuditLogEntry {
        val entry = AuditLogEntry(
            id = "audit-${clock()}-${entries.value.size}",
            action = action,
            entityId = entityId,
            actorId = actorId,
            timestamp = clock(),
            details = details,
        )
        entries.update { it + entry }
        return entry
    }

    override suspend fun clearLog(): Boolean {
        val hadEntries = entries.value.isNotEmpty()
        entries.value = emptyList()
        return hadEntries
    }
}
