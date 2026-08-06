package com.motosos.driver.data.repository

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
        val repository = MonitorRepositoryImpl()

        assertNull(repository.observeLink().first())
    }

    @Test
    fun `linkWithCode creates a linked monitor link`() = runTest {
        val repository = MonitorRepositoryImpl()

        val created = repository.linkWithCode(" ABC-123 ")

        assertEquals(MonitorLinkStatus.Linked, created.status)
        assertEquals("ABC-123", created.bindingCode)
        assertEquals("Conductor de prueba", created.driverName)
        assertEquals(created.id, repository.observeLink().first()?.id)
    }

    @Test
    fun `linkWithCode rejects a blank code`() = runTest {
        val repository = MonitorRepositoryImpl()

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.linkWithCode("   ") }
        }
    }

    @Test
    fun `revokeLink clears the current link`() = runTest {
        val repository = MonitorRepositoryImpl()
        repository.linkWithCode("ABC-123")

        val revoked = repository.revokeLink()

        assertEquals(MonitorLinkStatus.Revoked, revoked?.status)
        assertNull(repository.observeLink().first())
    }

    @Test
    fun `revokeLink without a link returns null`() = runTest {
        val repository = MonitorRepositoryImpl()

        assertNull(repository.revokeLink())
    }
}
