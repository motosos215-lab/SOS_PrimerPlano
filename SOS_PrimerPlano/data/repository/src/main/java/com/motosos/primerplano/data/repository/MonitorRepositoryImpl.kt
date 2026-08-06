package com.motosos.driver.data.repository

import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.model.MonitorAlertStatus
import com.motosos.driver.domain.model.MonitorLink
import com.motosos.driver.domain.model.MonitorLinkStatus
import com.motosos.driver.domain.model.MonitorLogEntry
import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.repository.AuditLogRepository
import com.motosos.driver.domain.repository.MonitorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonitorRepositoryImpl @Inject constructor(
    private val auditLogRepository: AuditLogRepository,
) : MonitorRepository {

    private val link = MutableStateFlow<MonitorLink?>(null)
    private val alerts = MutableStateFlow<List<MonitorAlert>>(emptyList())
    private val log = MutableStateFlow<List<MonitorLogEntry>>(emptyList())

    override fun observeLink(): Flow<MonitorLink?> = link.asStateFlow()

    override suspend fun linkWithCode(bindingCode: String): MonitorLink {
        val normalized = bindingCode.trim()
        require(normalized.isNotBlank()) { "El codigo de vinculacion no puede estar vacio" }
        val created = MonitorLink(
            id = "link-${System.currentTimeMillis()}",
            bindingCode = normalized,
            driverName = DEMO_DRIVER_NAME,
            driverPhone = DEMO_DRIVER_PHONE,
            linkedAt = System.currentTimeMillis(),
            status = MonitorLinkStatus.Linked,
        )
        link.value = created
        return created
    }

    override suspend fun revokeLink(): MonitorLink? {
        val current = link.value ?: return null
        val revoked = current.copy(status = MonitorLinkStatus.Revoked)
        link.value = null
        return revoked
    }

    override fun observeAlerts(): Flow<List<MonitorAlert>> = alerts.asStateFlow()

    override suspend fun refreshAlerts() {
        // Consulta el backend cuando EPIC-14 este disponible; por ahora conserva el estado local.
    }

    override suspend fun acknowledgeAlert(alertId: String): MonitorAlert {
        val current = alerts.value.firstOrNull { it.id == alertId }
            ?: error("No existe la alerta $alertId")
        val acknowledged = current.copy(status = MonitorAlertStatus.Acknowledged)
        alerts.update { list -> list.map { if (it.id == alertId) acknowledged else it } }
        appendLog(alertId, "Alerta confirmada por el contacto monitor")
        auditLogRepository.record(AuditAction.ReceiptConfirmed, entityId = alertId)
        return acknowledged
    }

    override fun observeIncidentLog(alertId: String): Flow<List<MonitorLogEntry>> =
        log.asStateFlow().map { entries -> entries.filter { it.alertId == alertId } }

    override suspend fun closeIncident(alertId: String): MonitorAlert {
        val current = alerts.value.firstOrNull { it.id == alertId }
            ?: error("No existe la alerta $alertId")
        val closed = current.copy(status = MonitorAlertStatus.Closed)
        alerts.update { list -> list.map { if (it.id == alertId) closed else it } }
        appendLog(alertId, "Caso cerrado por el contacto monitor")
        auditLogRepository.record(AuditAction.CaseClosed, entityId = alertId)
        return closed
    }

    fun emitAlertForDemo(alert: MonitorAlert) {
        alerts.update { it + alert }
        appendLog(alert.id, "Alerta de incidente recibida")
    }

    private fun appendLog(alertId: String, message: String) {
        log.update { entries ->
            entries + MonitorLogEntry(
                id = "log-${System.currentTimeMillis()}-${entries.size}",
                alertId = alertId,
                message = message,
                occurredAt = System.currentTimeMillis(),
            )
        }
    }

    private companion object {
        const val DEMO_DRIVER_NAME = "Conductor de prueba"
        const val DEMO_DRIVER_PHONE = "+52 55 0000 0000"
    }
}
