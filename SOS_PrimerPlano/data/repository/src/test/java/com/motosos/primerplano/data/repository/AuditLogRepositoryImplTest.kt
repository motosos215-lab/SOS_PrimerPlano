package com.motosos.driver.data.repository

import com.motosos.driver.domain.audit.AuditAction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditLogRepositoryImplTest {

    @Test
    fun `log starts empty`() = runTest {
        val repo = AuditLogRepositoryImpl()

        assertTrue(repo.observeLog().first().isEmpty())
    }

    @Test
    fun `record appends an entry with metadata`() = runTest {
        val repo = AuditLogRepositoryImpl(clock = { 9_000L })

        val entry = repo.record(
            action = AuditAction.IncidentCreated,
            entityId = "inc-1",
            actorId = "user-1",
            details = "detalle",
        )

        assertEquals(AuditAction.IncidentCreated, entry.action)
        assertEquals("inc-1", entry.entityId)
        assertEquals("user-1", entry.actorId)
        assertEquals(9_000L, entry.timestamp)
        assertEquals(1, repo.observeLog().first().size)
    }

    @Test
    fun `every audit action can be recorded`() = runTest {
        val repo = AuditLogRepositoryImpl()

        AuditAction.entries.forEach { action ->
            repo.record(action)
        }

        val recorded = repo.observeLog().first().map { it.action }
        assertEquals(AuditAction.entries, recorded)
        assertEquals(11, recorded.size)
    }

    @Test
    fun `clearLog empties the log`() = runTest {
        val repo = AuditLogRepositoryImpl()
        repo.record(AuditAction.TripStarted)

        assertTrue(repo.clearLog())
        assertFalse(repo.clearLog())
        assertTrue(repo.observeLog().first().isEmpty())
    }
}
