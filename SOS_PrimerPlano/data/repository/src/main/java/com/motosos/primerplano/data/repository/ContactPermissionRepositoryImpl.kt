package com.motosos.driver.data.repository

import com.motosos.driver.domain.privacy.ContactPermission
import com.motosos.driver.domain.repository.ContactPermissionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ContactPermissionRepositoryImpl(
    private val clock: () -> Long = System::currentTimeMillis,
) : ContactPermissionRepository {

    private val permissions = MutableStateFlow<List<ContactPermission>>(emptyList())

    override fun observePermissions(): Flow<List<ContactPermission>> = permissions.asStateFlow()

    override suspend fun provisionContact(
        contactId: String,
        displayName: String?,
    ): ContactPermission {
        val normalized = contactId.trim()
        require(normalized.isNotBlank()) { "El contacto no puede estar vacio" }
        val existing = permissions.value.firstOrNull { it.contactId == normalized }
        if (existing != null) return existing
        val created = ContactPermission(contactId = normalized, displayName = displayName)
        permissions.update { it + created }
        return created
    }

    override suspend fun updatePermission(
        contactId: String,
        canViewLocation: Boolean?,
        canViewHistory: Boolean?,
        canCloseCases: Boolean?,
    ): ContactPermission {
        val current = permissions.value.firstOrNull { it.contactId == contactId }
            ?: error("No existe el contacto $contactId")
        val updated = current.copy(
            canViewLocation = canViewLocation ?: current.canViewLocation,
            canViewHistory = canViewHistory ?: current.canViewHistory,
            canCloseCases = canCloseCases ?: current.canCloseCases,
        )
        permissions.update { list -> list.map { if (it.contactId == contactId) updated else it } }
        return updated
    }

    override suspend fun revokeContact(contactId: String): Boolean {
        val removed = permissions.value.firstOrNull { it.contactId == contactId }
            ?: return false
        permissions.update { list -> list.filterNot { it.contactId == contactId } }
        return true
    }
}
