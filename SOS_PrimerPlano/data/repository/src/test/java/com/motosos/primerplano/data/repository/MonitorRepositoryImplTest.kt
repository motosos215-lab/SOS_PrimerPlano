package com.motosos.driver.data.repository

import com.motosos.driver.domain.audit.AuditAction
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.model.MonitorAlertStatus
import com.motosos.driver.domain.model.MonitorLinkStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class MonitorRepositoryImplTest {

    @Test
    fun `observeLink starts with no link`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)

        assertNull(repository.observeLink().first())
    }

    @Test
    fun `linkWithCode creates a linked monitor link`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)

        val created = repository.linkWithCode(" ABC-123 ")

        assertEquals(MonitorLinkStatus.Linked, created.status)
        assertEquals("ABC-123", created.bindingCode)
        assertEquals("Conductor de prueba", created.driverName)
        assertEquals(created.id, repository.observeLink().first()?.id)
    }

    @Test
    fun `linkWithCode rejects a blank code`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.linkWithCode("   ") }
        }
    }

    @Test
    fun `revokeLink clears the current link`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)
        repository.linkWithCode("ABC-123")

        val revoked = repository.revokeLink()

        assertEquals(MonitorLinkStatus.Revoked, revoked?.status)
        assertNull(repository.observeLink().first())
    }

    @Test
    fun `revokeLink without a link returns null`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)

        assertNull(repository.revokeLink())
    }

    @Test
    fun `observeAlerts starts empty and emits emitted alerts`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)

        repository.emitAlertForDemo(alert(id = "a1"))

        assertEquals(listOf("a1"), repository.observeAlerts().first().map { it.id })
    }

    @Test
    fun `acknowledgeAlert marks the alert as acknowledged`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)
        repository.emitAlertForDemo(alert(id = "a1"))

        val acknowledged = repository.acknowledgeAlert("a1")

        assertEquals(MonitorAlertStatus.Acknowledged, acknowledged.status)
        assertEquals(
            MonitorAlertStatus.Acknowledged,
            repository.observeAlerts().first().first().status,
        )
    }

    @Test
    fun `refreshAlerts preserves local state`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)
        repository.emitAlertForDemo(alert(id = "a1"))

        repository.refreshAlerts()

        assertEquals(1, repository.observeAlerts().first().size)
    }

    @Test
    fun `observeIncidentLog returns entries for the alert`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)
        repository.emitAlertForDemo(alert(id = "a1"))
        repository.acknowledgeAlert("a1")

        val entries = repository.observeIncidentLog("a1").first()

        assertEquals(2, entries.size)
        assertEquals(listOf("Alerta de incidente recibida", "Alerta confirmada por el contacto monitor"), entries.map { it.message })
    }

    @Test
    fun `closeIncident marks the alert closed and logs it`() = runTest {
        val repository = MonitorRepositoryImpl(NoopAuditLogRepository)
        repository.emitAlertForDemo(alert(id = "a1"))
        repository.acknowledgeAlert("a1")

        val closed = repository.closeIncident("a1")

        assertEquals(MonitorAlertStatus.Closed, closed.status)
        assertEquals(
            "Caso cerrado por el contacto monitor",
            repository.observeIncidentLog("a1").first().last().message,
        )
    }

    @Test
    fun `audit log records incident and case actions`() = runTest {
        val audit = AuditLogRepositoryImpl()
        val repository = MonitorRepositoryImpl(auditLogRepository = audit)
        repository.emitAlertForDemo(alert(id = "a1"))

        repository.acknowledgeAlert("a1")
        repository.closeIncident("a1")

        val actions = audit.observeLog().first().map { it.action }
        assertEquals(listOf(AuditAction.ReceiptConfirmed, AuditAction.CaseClosed), actions)
    }

    private fun alert(id: String) = MonitorAlert(
        id = id,
        tripId = "trip-1",
        type = IncidentType.PossibleAccident,
        severity = IncidentSeverity.Critical,
        occurredAt = System.currentTimeMillis(),
        driverName = "Conductor de prueba",
    )
}
