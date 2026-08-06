package com.motosos.driver.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class ContactPermissionRepositoryImplTest {

    @Test
    fun `permissions start empty`() = runTest {
        val repo = ContactPermissionRepositoryImpl()

        assertTrue(repo.observePermissions().first().isEmpty())
    }

    @Test
    fun `provisionContact creates contact with no privileges`() = runTest {
        val repo = ContactPermissionRepositoryImpl()

        val created = repo.provisionContact("contacto-1", "Juan")

        assertEquals("contacto-1", created.contactId)
        assertEquals("Juan", created.displayName)
        assertFalse(created.canViewLocation)
        assertFalse(created.canViewHistory)
        assertFalse(created.canCloseCases)
    }

    @Test
    fun `provisionContact is idempotent`() = runTest {
        val repo = ContactPermissionRepositoryImpl()
        repo.provisionContact("contacto-1", "Juan")

        val again = repo.provisionContact("contacto-1", "Juan 2")

        assertEquals("Juan", again.displayName)
        assertEquals(1, repo.observePermissions().first().size)
    }

    @Test
    fun `provisionContact rejects blank ids`() = runTest {
        val repo = ContactPermissionRepositoryImpl()

        try {
            repo.provisionContact("   ")
            fail("deberia lanzar IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            assertTrue(true)
        }
    }

    @Test
    fun `updatePermission changes only requested flags`() = runTest {
        val repo = ContactPermissionRepositoryImpl()
        repo.provisionContact("contacto-1")

        val updated = repo.updatePermission(
            contactId = "contacto-1",
            canViewLocation = true,
        )

        assertTrue(updated.canViewLocation)
        assertFalse(updated.canViewHistory)
        assertFalse(updated.canCloseCases)
    }

    @Test
    fun `updatePermission keeps existing values for null flags`() = runTest {
        val repo = ContactPermissionRepositoryImpl()
        repo.provisionContact("contacto-1")
        repo.updatePermission("contacto-1", canViewLocation = true)

        val updated = repo.updatePermission("contacto-1", canCloseCases = true)

        assertTrue(updated.canViewLocation)
        assertTrue(updated.canCloseCases)
    }

    @Test
    fun `updatePermission fails for unknown contact`() = runTest {
        val repo = ContactPermissionRepositoryImpl()

        try {
            repo.updatePermission("contacto-inexistente")
            fail("deberia lanzar IllegalStateException")
        } catch (e: IllegalStateException) {
            assertTrue(true)
        }
    }

    @Test
    fun `revokeContact removes the contact`() = runTest {
        val repo = ContactPermissionRepositoryImpl()
        repo.provisionContact("contacto-1")

        assertTrue(repo.revokeContact("contacto-1"))

        assertEquals(0, repo.observePermissions().first().size)
    }

    @Test
    fun `revokeContact returns false for unknown contact`() = runTest {
        val repo = ContactPermissionRepositoryImpl()

        assertFalse(repo.revokeContact("contacto-inexistente"))
    }
}
